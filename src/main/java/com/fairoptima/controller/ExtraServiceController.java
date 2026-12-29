package com.fairoptima.controller;

import com.fairoptima.dto.request.ExtraServicePatchRequest;
import com.fairoptima.dto.request.ExtraServiceRequest;
import com.fairoptima.dto.response.ExtraServiceResponse;
import com.fairoptima.service.ExtraServiceCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/extra-services")
@Tag(name = "Extra Services", description = "Rezervasyona eklenebilen ek hizmet kataloğu")
public class ExtraServiceController {

    private final ExtraServiceCatalogService extraServiceCatalogService;

    public ExtraServiceController(ExtraServiceCatalogService extraServiceCatalogService) {
        this.extraServiceCatalogService = extraServiceCatalogService;
    }

    @GetMapping
    @Operation(summary = "Ek hizmetleri listele")
    public List<ExtraServiceResponse> getAll() {
        return extraServiceCatalogService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "ID ile ek hizmet getir")
    public ExtraServiceResponse getById(@PathVariable Long id) {
        return extraServiceCatalogService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Yeni ek hizmet oluştur (Sadece ADMIN)")
    public ResponseEntity<ExtraServiceResponse> create(@Valid @RequestBody ExtraServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(extraServiceCatalogService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Ek hizmeti tamamen güncelle (Sadece ADMIN)")
    public ExtraServiceResponse update(@PathVariable Long id, @Valid @RequestBody ExtraServiceRequest request) {
        return extraServiceCatalogService.update(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Ek hizmeti kısmen güncelle (Sadece ADMIN)")
    public ExtraServiceResponse patch(@PathVariable Long id, @Valid @RequestBody ExtraServicePatchRequest request) {
        return extraServiceCatalogService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Ek hizmeti sil (Sadece ADMIN)", description = "Bir rezervasyonda kullanılıyorsa silinemez")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        extraServiceCatalogService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
