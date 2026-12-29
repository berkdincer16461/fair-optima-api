package com.fairoptima.dto.response;

import java.util.List;

/** Belgelere dayanan yanıt. answerable false ise kaynak listesi boştur. */
public record DocumentAnswerResponse(boolean answerable, String answer, List<Source> sources) {

    /** Kaynaklar sunucunun bulduğu parçalardan üretilir, modelin yazdığı başlık kullanılmaz. */
    public record Source(String documentId, String chunkId, String title) {}
}
