package com.fairoptima.service;

import com.fairoptima.dto.request.BoothPatchRequest;
import com.fairoptima.dto.request.BoothRequest;
import com.fairoptima.dto.response.BoothResponse;
import java.util.List;

public interface BoothService {
    BoothResponse create(BoothRequest request);
    BoothResponse getById(Long id);
    List<BoothResponse> getAll();
    List<BoothResponse> getAvailableByFairId(Long fairId);
    BoothResponse update(Long id, BoothRequest request);
    BoothResponse patch(Long id, BoothPatchRequest request);
    void delete(Long id);
}