package com.fairoptima.service;

import com.fairoptima.dto.request.BoothSuggestionRequest;
import com.fairoptima.dto.response.BoothSuggestionResponse;

public interface BoothSuggestionService {
    BoothSuggestionResponse suggest(BoothSuggestionRequest request);
}
