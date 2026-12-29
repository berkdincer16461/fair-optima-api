package com.fairoptima.service;

import com.fairoptima.ai.AiGateway;
import com.fairoptima.ai.AiQuota;
import com.fairoptima.ai.ModelBoothSuggestion;
import com.fairoptima.dto.CompanyResponse;
import com.fairoptima.dto.request.BoothSuggestionRequest;
import com.fairoptima.dto.response.BoothSuggestionResponse;
import com.fairoptima.dto.response.BoothTypeResponse;
import com.fairoptima.exception.AiException;
import com.fairoptima.exception.ResourceNotFoundException;
import com.fairoptima.security.AdminLoginExtension;
import com.fairoptima.service.impl.BoothSuggestionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(AdminLoginExtension.class)
class BoothSuggestionServiceTest {

    private final CompanyService companies = mock(CompanyService.class);
    private final BoothTypeService types = mock(BoothTypeService.class);
    private final AiGateway gateway = mock(AiGateway.class);
    private final AiQuota quota = mock(AiQuota.class);
    private final BoothSuggestionService service = new BoothSuggestionServiceImpl(companies, types, gateway, quota, null, null);
    private final BoothSuggestionRequest request = new BoothSuggestionRequest(1L, "2,5 kW guc, masa gerekiyor");

    @BeforeEach
    void setUp() {
        when(companies.getById(1L)).thenReturn(new CompanyResponse(1L, "GizliAd", "Yazilim", "gizli@x.com", null, null, null));
        when(types.getAll()).thenReturn(List.of(
                new BoothTypeResponse(7L, "Mini", BigDecimal.ONE, 1.0, 1),
                new BoothTypeResponse(8L, "Standart", BigDecimal.TEN, 3.0, 2)));
    }

    private void modelReturns(double kw, int ports, String type) {
        when(gateway.ask(any(), any(), any(), any(), any(), any()))
                .thenReturn(new ModelBoothSuggestion(kw, ports, type, "Yeterli guc saglar."));
    }

    @Test
    void validSuggestion_usesDatabaseRecord_andSendsMinimalData() {
        modelReturns(3, 2, "standart");
        BoothSuggestionResponse response = service.suggest(request);
        assertEquals(8L, response.boothType().id());
        assertTrue(response.meetsRequirements());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> params = ArgumentCaptor.forClass(Map.class);
        verify(gateway).ask(any(), any(), any(), params.capture(), any(), any());
        assertEquals("2.5 kW guc, masa gerekiyor", params.getValue().get("requirements"));
        assertFalse(params.getValue().toString().toLowerCase().contains("gizli"));
    }

    @Test
    void unknownType_orInsufficientType_is502() {
        modelReturns(3, 2, "Uydurma");
        assertEquals(502, assertThrows(AiException.class, () -> service.suggest(request)).getStatus().value());
        modelReturns(3, 2, "Mini");
        assertEquals(502, assertThrows(AiException.class, () -> service.suggest(request)).getStatus().value());
    }

    @Test
    void numberMisreadByModel_isCorrectedFromText() {
        modelReturns(1, 1, "Mini"); // metinde 2,5 kW yazıyor, Mini 1 kW
        assertEquals(502, assertThrows(AiException.class, () -> service.suggest(request)).getStatus().value());
        modelReturns(2, 1, "Standart");
        assertEquals(2.5, service.suggest(request).requiredPowerKw());
    }

    @Test
    void whenNoTypeIsEnough_saysSo() {
        modelReturns(50, 2, "Standart");
        assertFalse(service.suggest(request).meetsRequirements());
        assertNull(service.suggest(request).cheapestSuitableType());
    }

    @Test
    void needlesslyExpensiveChoice_isShownWithCheaperAlternative() {
        modelReturns(1, 1, "Standart");
        BoothSuggestionResponse response = service.suggest(new BoothSuggestionRequest(1L, "Sadece masa yeterli"));
        assertEquals("Standart", response.boothType().name());
        assertEquals("Mini", response.cheapestSuitableType().name());
    }

    @Test
    void someoneElsesCompany_neverReachesModel() {
        when(companies.getById(1L)).thenThrow(new ResourceNotFoundException("yok"));
        assertThrows(ResourceNotFoundException.class, () -> service.suggest(request));
        verifyNoInteractions(gateway, quota);
    }
}
