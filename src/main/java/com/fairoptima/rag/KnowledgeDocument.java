package com.fairoptima.rag;

/** resources/knowledge altındaki bir belge. */
public record KnowledgeDocument(String id, String title, AccessLevel access, String body) {

    /**
     * Dosyanın başındaki id, title ve access alanlarını okur. Eksik veya geçersiz alan uygulamayı durdurur:
     * erişim düzeyi yazılmamış belge yanlışlıkla herkese açılmamalı.
     */
    public static KnowledgeDocument parse(String fileName, String text) {
        String[] parts = text.replace("\r\n", "\n").split("(?m)^---\\n", 3);
        if (parts.length != 3 || !parts[0].isBlank()) {
            throw new IllegalStateException("Belge başlığı eksik: " + fileName);
        }
        return new KnowledgeDocument(field(parts[1], "id", fileName), field(parts[1], "title", fileName),
                AccessLevel.valueOf(field(parts[1], "access", fileName)), parts[2].strip());
    }

    private static String field(String header, String name, String fileName) {
        return header.lines().filter(l -> l.startsWith(name + ":"))
                .map(l -> l.substring(name.length() + 1).strip()).filter(v -> !v.isEmpty()).findFirst()
                .orElseThrow(() -> new IllegalStateException("Belgede " + name + " alanı eksik: " + fileName));
    }
}
