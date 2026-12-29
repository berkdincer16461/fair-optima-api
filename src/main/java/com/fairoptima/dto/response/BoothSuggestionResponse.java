package com.fairoptima.dto.response;

/**
 * Doğrulanmış stant tipi önerisi. Hiçbir kaydı değiştirmez.
 * boothType bilgileri modelden değil veritabanından gelir.
 * cheapestSuitableType modelin değil sunucunun hesabıdır: belirtilen güç ve ağ ihtiyacını karşılayan
 * en düşük fiyat çarpanlı tip. Hiçbiri yetmiyorsa null. Model gereksiz pahalı bir tip seçerse fark burada görünür.
 */
public record BoothSuggestionResponse(
        BoothTypeResponse boothType,
        Double requiredPowerKw,
        Integer requiredNetworkPorts,
        boolean meetsRequirements,
        String reason,
        BoothTypeResponse cheapestSuitableType
) {}
