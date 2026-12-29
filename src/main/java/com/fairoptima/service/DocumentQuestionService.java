package com.fairoptima.service;

import com.fairoptima.dto.request.DocumentQuestionRequest;
import com.fairoptima.dto.response.DocumentAnswerResponse;
import com.fairoptima.dto.response.IndexReportResponse;

public interface DocumentQuestionService {
    DocumentAnswerResponse answer(DocumentQuestionRequest request);
    IndexReportResponse refreshIndex();
}
