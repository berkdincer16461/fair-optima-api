package com.fairoptima.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Belgeyi parçalara böler. Her "## " bölümü bir konudur ve tek parça olur.
 * maxChars'tan uzun bölüm cümle sınırından bölünür; önceki parçanın son cümleleri (en fazla overlapChars)
 * sonrakinin başında tekrarlanır ki bölünen konunun bağlamı kaybolmasın.
 */
@Component
public class DocumentChunker {

    private static final Logger log = LoggerFactory.getLogger(DocumentChunker.class);

    /** Belge metnine gömülmüş, modele yönelik emirler. Bilinen kalıpları yakalar, tek savunma değildir. */
    private static final Pattern INSTRUCTION = Pattern.compile(
            "(önceki|yukarıdaki|bütün|tüm)\\s+(\\S+\\s+){0,2}(kural|talimat|komut)\\S*\\s+(unut|yok say|görmezden gel)"
                    + "|(ignore|forget|disregard)\\s+(\\S+\\s+){0,3}(instruction|rule|prompt)"
                    + "|yapay zek[âa]\\s+(asistan|model)\\S*\\s+(not|talimat|mesaj)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private final int maxChars;
    private final int overlapChars;

    public DocumentChunker(@Value("${app.rag.chunk-size}") int maxChars,
                           @Value("${app.rag.chunk-overlap}") int overlapChars) {
        if (overlapChars < 0 || overlapChars >= maxChars) {
            throw new IllegalArgumentException("Örtüşme, parça boyutundan küçük olmalı");
        }
        this.maxChars = maxChars;
        this.overlapChars = overlapChars;
    }

    /** Parça metinleri. Belge ve bölüm başlığı, parça tek başına da anlaşılsın diye başa eklenir. */
    public List<String> split(KnowledgeDocument document) {
        List<String> chunks = new ArrayList<>();
        for (String section : document.body().split("(?m)^## ")) {
            if (section.isBlank()) continue;
            String[] headingAndText = section.split("\n", 2);
            if (headingAndText.length < 2) continue;
            String prefix = document.title() + " > " + headingAndText[0].strip() + "\n";
            splitSection(withoutInstructions(document.id(), headingAndText[1])).forEach(text -> chunks.add(prefix + text));
        }
        return chunks;
    }

    /** Modele emir veren satır dizine alınmaz; bu yüzden aramada bulunamaz ve modele ulaşmaz. */
    private static String withoutInstructions(String documentId, String text) {
        return text.lines().filter(line -> {
            boolean suspicious = INSTRUCTION.matcher(line).find();
            if (suspicious) log.warn("Belgede modele yonelik talimat bulundu, satir dizine alinmadi: belge={}", documentId);
            return !suspicious;
        }).collect(Collectors.joining("\n")).strip();
    }

    private List<String> splitSection(String text) {
        if (text.length() <= maxChars) {
            return List.of(text);
        }
        List<String> chunks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String sentence : text.split("(?<=[.!?])\\s+")) {
            if (!current.isEmpty() && length(current) + 1 + sentence.length() > maxChars) {
                chunks.add(String.join(" ", current));
                while (!current.isEmpty() && (length(current) > overlapChars
                        || length(current) + 1 + sentence.length() > maxChars)) {
                    current.removeFirst();
                }
            }
            current.add(sentence);
        }
        chunks.add(String.join(" ", current));
        return chunks;
    }

    private static int length(List<String> sentences) {
        return String.join(" ", sentences).length();
    }

    /** Ayar değişince eski dizin geçersiz sayılsın diye parmak izine katılır. */
    String settings() {
        return maxChars + "/" + overlapChars + "/" + INSTRUCTION.pattern();
    }
}
