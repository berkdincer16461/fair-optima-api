package com.fairoptima.config;

import com.fairoptima.exception.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SCHEME = "bearerAuth";

    @Bean
    public OpenAPI fairOptimaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FairOptima REST API")
                        .description("Kariyer Fuari Stant ve Kaynak Optimizasyon Sistemi. "
                                + "Token almak icin kimlik servisine (http://localhost:8082) POST /auth/login istegini "
                                + "username ve password alanlariyla gonderin, "
                                + "donen accessToken degerini Authorize dugmesine yapistirin.")
                        .version("1.0.0"))
                .components(new Components().addSecuritySchemes(SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME));
    }

    /** Bütün işlemlere ortak hata yanıtlarını (ErrorResponse) ekler; her controller'da tekrar yazmak gerekmez. */
    @Bean
    public OpenApiCustomizer errorResponses() {
        return openApi -> {
            ModelConverters.getInstance().readAll(ErrorResponse.class).forEach(openApi.getComponents()::addSchemas);
            openApi.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
                ApiResponses responses = operation.getResponses();
                if (method != PathItem.HttpMethod.GET || path.contains("{") || path.contains("quote")) {
                    addError(responses, "400", "Geçersiz istek veya iş kuralı ihlali");
                }
                addError(responses, "401", "Token yok, geçersiz veya süresi dolmuş");
                addError(responses, "403", "İşlem için gereken kapsam yok");
                if (path.contains("{") || path.endsWith("/booth-suggestions")
                        || (path.equals("/api/reservations") && method == PathItem.HttpMethod.POST)) {
                    addError(responses, "404", "Kayıt yok veya başka bir kullanıcıya ait");
                }
                addError(responses, "503", path.startsWith("/api/ai")
                        ? "Yapay zekâ modeline, veritabanına veya kimlik servisine erişilemiyor"
                        : "Veritabanına veya kimlik servisine erişilemiyor");
                if (path.startsWith("/api/ai")) {
                    if (!path.endsWith("/index")) {
                        addError(responses, "429", "Kullanıcı kotası doldu (Retry-After başlığı)");
                        addError(responses, "502", "Model geçersiz çıktı üretti");
                    }
                    addError(responses, "504", "Model zamanında yanıt vermedi");
                }
            }));
        };
    }

    private static void addError(ApiResponses responses, String code, String description) {
        responses.addApiResponse(code, new ApiResponse().description(description)
                .content(new Content().addMediaType("application/json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")))));
    }
}
