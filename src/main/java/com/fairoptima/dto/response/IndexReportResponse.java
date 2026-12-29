package com.fairoptima.dto.response;

public record IndexReportResponse(int indexedDocuments, int skippedDocuments, int removedDocuments, int totalChunks) {}
