package com.fairoptima.rag;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Modelin ham yanıtı. Sıra bilinçli: önce kanıt (birebir alıntı ve kaynağı), sonra karar, en son yanıt. */
public record ModelAnswer(
        @NotNull @Size(max = 800) String quote,
        @NotNull @Size(max = 10) List<@NotNull String> sourceChunkIds,
        @NotNull Boolean answerable,
        @NotNull @Size(max = 1200) String answer
) {}
