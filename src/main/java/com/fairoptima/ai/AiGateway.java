package com.fairoptima.ai;

import com.fairoptima.exception.AiException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.lang.reflect.RecordComponent;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Dil modeline açılan tek kapı. Hata çevirisi ve çıktı denetimi burada yapılır;
 * çağıran servis ya doğrulanmış bir record alır ya da AiException.
 * Kotayı servisler, modele ilk gidişten önce AiQuota ile düşer. İstem ve yanıt metni loga yazılmaz.
 */
@Component
public class AiGateway {

    private static final Logger log = LoggerFactory.getLogger(AiGateway.class);

    private final ChatClient chatClient;
    private final Validator validator;

    public AiGateway(ChatClient.Builder builder, Validator validator) {
        this.chatClient = builder.build();
        this.validator = validator;
    }

    /**
     * @param system       sabit kurallar; kullanıcı metni buraya asla konmaz
     * @param userTemplate kullanıcı mesajının şablonu, params ile doldurulur
     * @param schemaEditor çıktı şemasını daraltmak için (ör. izinli değerler listesi)
     */
    public <T> T ask(String operation, Resource system, Resource userTemplate, Map<String, Object> params,
                     Class<T> outputType, Consumer<Map<String, Object>> schemaEditor) {
        return ask(operation, system, userTemplate, params, outputType, schemaEditor, OllamaChatOptions.builder());
    }

    /** Modelin yanıttan önce düşünmesine izin verir: daha yavaş ama daha tutarlı. Düşünme metni kullanılmaz. */
    public <T> T askWithThinking(String operation, Resource system, Resource userTemplate, Map<String, Object> params,
                                 Class<T> outputType, Consumer<Map<String, Object>> schemaEditor, int maxTokens) {
        return ask(operation, system, userTemplate, params, outputType, schemaEditor,
                OllamaChatOptions.builder().enableThinking().numPredict(maxTokens));
    }

    private <T> T ask(String operation, Resource system, Resource userTemplate, Map<String, Object> params,
                      Class<T> outputType, Consumer<Map<String, Object>> schemaEditor,
                      OllamaChatOptions.Builder options) {
        BeanOutputConverter<T> converter = new BeanOutputConverter<>(outputType);
        Map<String, Object> schema = converter.getJsonSchemaMap();
        keepDeclaredOrder(schema, outputType);
        schemaEditor.accept(schema);

        return guard(operation, () -> {
            ChatResponse response = chatClient.prompt()
                    .options(options.format(schema))
                    .system(system)
                    .user(user -> user.text(userTemplate).params(params))
                    .call()
                    .chatResponse();
            return validate(parse(response, converter));
        });
    }

    /** Modele giden her işlemi (embedding dahil) süre kaydı ve hata çevirisiyle çalıştırır. */
    public <T> T guard(String operation, Supplier<T> call) {
        long start = System.nanoTime();
        String result = "HATA";
        try {
            T output = call.get();
            result = "BASARILI";
            return output;
        } catch (AiException ex) {
            result = ex.getStatus().name();
            throw ex;
        } catch (RuntimeException ex) {
            AiException translated = translate(ex);
            result = translated.getStatus().name();
            throw translated;
        } finally {
            log.info("Model cagrisi: islem={}, sonuc={}, sure={}ms", operation, result,
                    (System.nanoTime() - start) / 1_000_000);
        }
    }

    /**
     * Şema üreticisi alanları alfabetik sıralar, model de yanıtı bu sırayla yazar. Record'daki sıra korunur ki
     * model önce ihtiyacı çıkarsın, kararı sonra versin.
     */
    @SuppressWarnings("unchecked")
    private static void keepDeclaredOrder(Map<String, Object> schema, Class<?> recordType) {
        var properties = (Map<String, Object>) schema.get("properties");
        Map<String, Object> ordered = new LinkedHashMap<>();
        for (RecordComponent component : recordType.getRecordComponents()) {
            ordered.put(component.getName(), properties.get(component.getName()));
        }
        schema.put("properties", ordered);
        schema.put("required", List.copyOf(ordered.keySet()));
    }

    private <T> T parse(ChatResponse response, BeanOutputConverter<T> converter) {
        if (response == null || response.getResult() == null) {
            throw AiException.invalidOutput("yanıt boş");
        }
        // Çıktı sınırına takılan yanıt yarım kalmıştır
        if ("length".equalsIgnoreCase(response.getResult().getMetadata().getFinishReason())) {
            throw AiException.invalidOutput("yanıt izin verilen uzunluğu aştı");
        }
        String text = response.getResult().getOutput().getText();
        if (text == null || text.isBlank()) {
            throw AiException.invalidOutput("yanıt boş");
        }
        T output;
        try {
            output = converter.convert(text);
        } catch (RuntimeException ex) {
            throw AiException.invalidOutput("beklenen JSON biçiminde değil");
        }
        if (output == null) {
            throw AiException.invalidOutput("yanıt boş");
        }
        return output;
    }

    private <T> T validate(T output) {
        var violations = validator.validate(output);
        if (!violations.isEmpty()) {
            throw AiException.invalidOutput("geçersiz alanlar: " + violations.stream()
                    .map(ConstraintViolation::getPropertyPath).map(Object::toString)
                    .distinct().sorted().collect(Collectors.joining(", ")));
        }
        return output;
    }

    static AiException translate(RuntimeException ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpConnectTimeoutException) {
                return AiException.unavailable(ex);
            }
            if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
                return AiException.timeout(ex);
            }
        }
        Throwable root = NestedExceptionUtils.getMostSpecificCause(ex);
        log.warn("Model cagrisi basarisiz: {} <- {}", ex.getClass().getSimpleName(), root.getClass().getName());
        return AiException.unavailable(ex);
    }
}
