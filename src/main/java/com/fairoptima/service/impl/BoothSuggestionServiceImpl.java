package com.fairoptima.service.impl;

import com.fairoptima.ai.AiGateway;
import com.fairoptima.ai.AiQuota;
import com.fairoptima.ai.ModelBoothSuggestion;
import com.fairoptima.dto.request.BoothSuggestionRequest;
import com.fairoptima.dto.response.BoothSuggestionResponse;
import com.fairoptima.dto.response.BoothTypeResponse;
import com.fairoptima.exception.AiException;
import com.fairoptima.exception.BadRequestException;
import com.fairoptima.security.CurrentUser;
import com.fairoptima.service.BoothSuggestionService;
import com.fairoptima.service.BoothTypeService;
import com.fairoptima.service.CompanyService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * İhtiyaç metninden stant tipi önerir. Sıra önemlidir: yetki, kayıt sahipliği, kota, model, doğrulama.
 * Metot bilerek @Transactional değildir: model yanıtı beklenirken veritabanı bağlantısı tutulmaz.
 */
@Service
public class BoothSuggestionServiceImpl implements BoothSuggestionService {

    private static final Pattern POWER = Pattern.compile("(\\d{1,4}(?:\\.\\d{1,3})?)\\s*kw", Pattern.CASE_INSENSITIVE);
    private static final Pattern PORTS = Pattern.compile("(\\d{1,4})\\s*(?:a[ğg]\\s*)?port", Pattern.CASE_INSENSITIVE);

    private final CompanyService companyService;
    private final BoothTypeService boothTypeService;
    private final AiGateway aiGateway;
    private final AiQuota quota;
    private final Resource systemPrompt;
    private final Resource userPrompt;

    public BoothSuggestionServiceImpl(CompanyService companyService, BoothTypeService boothTypeService,
                                      AiGateway aiGateway, AiQuota quota,
                                      @Value("classpath:prompts/booth-suggestion-system.txt") Resource systemPrompt,
                                      @Value("classpath:prompts/booth-suggestion-user.txt") Resource userPrompt) {
        this.companyService = companyService;
        this.boothTypeService = boothTypeService;
        this.aiGateway = aiGateway;
        this.quota = quota;
        this.systemPrompt = systemPrompt;
        this.userPrompt = userPrompt;
    }

    @Override
    @PreAuthorize("hasAuthority('SCOPE_ai:use')")
    public BoothSuggestionResponse suggest(BoothSuggestionRequest request) {
        // Başkasının şirketi burada 404 olur, model hiç çağrılmaz
        String sector = companyService.getById(request.companyId()).sector();
        List<BoothTypeResponse> types = boothTypeService.getAll();
        if (types.isEmpty()) {
            throw new BadRequestException("Öneri yapılabilecek stant tipi tanımlı değil.");
        }

        // Modele yalnızca gerekenler gider: sektör, ihtiyaç metni ve stant tipleri (ad, e-posta, profil gitmez)
        String requirements = withDecimalPoints(request.requirements());
        Map<String, Object> params = Map.of(
                "types", types.stream().map(BoothSuggestionServiceImpl::describe).collect(Collectors.joining("\n")),
                "sector", sector,
                "requirements", requirements);
        quota.consume(CurrentUser.subject());
        ModelBoothSuggestion output = aiGateway.ask("stant-onerisi", systemPrompt, userPrompt, params,
                ModelBoothSuggestion.class,
                schema -> allowOnly(schema, types.stream().map(BoothTypeResponse::name).toList()));
        return toValidatedResponse(new ModelBoothSuggestion(
                Math.max(output.requiredPowerKw(), largestStated(POWER, requirements)),
                Math.max(output.requiredNetworkPorts(), (int) largestStated(PORTS, requirements)),
                output.boothTypeName(), output.reason()), types);
    }

    /** İş kuralları. Şema modele yol gösterir ama güvence bu denetimdir. */
    private BoothSuggestionResponse toValidatedResponse(ModelBoothSuggestion output, List<BoothTypeResponse> types) {
        BoothTypeResponse chosen = types.stream()
                .filter(t -> t.name().equalsIgnoreCase(output.boothTypeName().strip()))
                .findFirst()
                .orElseThrow(() -> AiException.invalidOutput("önerilen stant tipi veritabanında yok"));
        BoothTypeResponse cheapest = types.stream()
                .filter(t -> covers(t, output))
                .min(Comparator.comparing(BoothTypeResponse::priceMultiplier))
                .orElse(null);
        boolean meets = covers(chosen, output);
        if (!meets && cheapest != null) {
            throw AiException.invalidOutput("önerilen stant tipi belirtilen güç veya ağ ihtiyacını karşılamıyor");
        }
        return new BoothSuggestionResponse(chosen, output.requiredPowerKw(), output.requiredNetworkPorts(),
                meets, output.reason().strip(), cheapest);
    }

    private static boolean covers(BoothTypeResponse type, ModelBoothSuggestion need) {
        return type.defaultPowerKw() >= need.requiredPowerKw()
                && type.defaultNetworkPorts() >= need.requiredNetworkPorts();
    }

    /** Küçük model "3,5" değerini 3 okuyabiliyor; ondalık virgül noktaya çevrilir. */
    private static String withDecimalPoints(String text) {
        return text.replaceAll("(?<=\\d),(?=\\d)", ".");
    }

    /** Metinde açıkça yazan en büyük değer. Model sayıyı eksik okursa ihtiyaç küçümsenmesin. */
    private static double largestStated(Pattern pattern, String text) {
        return pattern.matcher(text).results().mapToDouble(m -> Double.parseDouble(m.group(1))).max().orElse(0);
    }

    private static String describe(BoothTypeResponse type) {
        return "- " + type.name() + ": en fazla " + type.defaultPowerKw() + " kW, en fazla "
                + type.defaultNetworkPorts() + " ağ portu, fiyat çarpanı " + type.priceMultiplier();
    }

    @SuppressWarnings("unchecked")
    private static void allowOnly(Map<String, Object> schema, List<String> names) {
        var properties = (Map<String, Map<String, Object>>) schema.get("properties");
        properties.get("boothTypeName").put("enum", names);
    }
}
