package com.fairoptima.rag;

/** Aramada bulunan parça. */
public record RetrievedChunk(String documentId, String chunkId, String title, String text, double score) {}
