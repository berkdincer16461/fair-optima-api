package com.fairoptima.rag;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Modelin ham yanıtı. Sıra bilinçli: önce kanıt (belgeden seçilen cümleler ve kaynağı), sonra karar, en son yanıt.
 * Alanın adı "answerable" değil: küçük model, yanıtı "hayır" olan sorularda onu false yapıyordu. */
public record ModelAnswer(
        @NotNull @Size(max = 5) List<@NotNull String> quotes,
        @NotNull @Size(max = 10) List<@NotNull String> sourceChunkIds,
        @NotNull Boolean coveredByDocuments,
        @NotNull @Size(max = 1200) String answer
) {}
