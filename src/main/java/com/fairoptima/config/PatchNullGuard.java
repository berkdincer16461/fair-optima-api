package com.fairoptima.config;

import com.fairoptima.exception.BadRequestException;
import com.fairoptima.exception.FieldErrorDetail;
import com.fairoptima.validation.RejectExplicitNulls;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Java nesnesine dönüşümden sonra "gönderilmedi" ile "null gönderildi" aynı görünür (ikisi de null).
 * Bu yüzden ham JSON'a dönüşümden önce bakılır.
 */
@ControllerAdvice
public class PatchNullGuard extends RequestBodyAdviceAdapter {

    private final ObjectMapper objectMapper;

    public PatchNullGuard(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(MethodParameter parameter, Type targetType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return parameter.getParameterType().isRecord()
                && parameter.getParameterType().isAnnotationPresent(RejectExplicitNulls.class);
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage input, MethodParameter parameter, Type targetType,
                                           Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
        byte[] body = input.getBody().readAllBytes();
        List<FieldErrorDetail> errors = findExplicitNulls(body, parameter.getParameterType());
        if (!errors.isEmpty()) {
            throw new BadRequestException("Geçersiz istek: null değer gönderilemez", errors);
        }
        return new HttpInputMessage() {
            @Override
            public InputStream getBody() {
                return new ByteArrayInputStream(body);
            }

            @Override
            public HttpHeaders getHeaders() {
                return input.getHeaders();
            }
        };
    }

    private List<FieldErrorDetail> findExplicitNulls(byte[] body, Class<?> type) {
        List<FieldErrorDetail> errors = new ArrayList<>();
        JsonNode root;
        try {
            root = objectMapper.readTree(body);
        } catch (JacksonException e) {
            return errors; // Bozuk JSON'u asıl dönüştürücü raporlar
        }
        for (RecordComponent component : type.getRecordComponents()) {
            JsonNode node = root.get(component.getName());
            if (node != null && node.isNull()) {
                errors.add(new FieldErrorDetail(component.getName(),
                        "null olamaz; değiştirmek istemiyorsanız alanı göndermeyin"));
            }
        }
        return errors;
    }
}
