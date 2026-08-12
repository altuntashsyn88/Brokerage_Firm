package com.brokerage.dto;

import com.brokerage.domain.Asset;

import java.math.BigDecimal;

public record AssetResponse(
        String customerId,
        String assetName,
        BigDecimal size,
        BigDecimal usableSize
) {
    public static AssetResponse from(Asset asset) {
        return new AssetResponse(
                asset.getCustomerId(),
                asset.getAssetName(),
                asset.getSize(),
                asset.getUsableSize()
        );
    }
}
