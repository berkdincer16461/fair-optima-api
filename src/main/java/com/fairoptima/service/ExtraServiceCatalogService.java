package com.fairoptima.service;

import com.fairoptima.dto.request.ExtraServicePatchRequest;
import com.fairoptima.dto.request.ExtraServiceRequest;
import com.fairoptima.dto.response.ExtraServiceResponse;

import java.util.List;

public interface ExtraServiceCatalogService {
    ExtraServiceResponse create(ExtraServiceRequest request);
    ExtraServiceResponse getById(Long id);
    List<ExtraServiceResponse> getAll();
    ExtraServiceResponse update(Long id, ExtraServiceRequest request);
    ExtraServiceResponse patch(Long id, ExtraServicePatchRequest request);
    void delete(Long id);
}
