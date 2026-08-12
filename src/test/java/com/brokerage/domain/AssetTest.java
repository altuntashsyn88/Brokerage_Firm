package com.brokerage.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssetTest {

    @Test
    void reserve_reducesUsableSize() {
        Asset asset = new Asset("C001", "THYAO", new BigDecimal("100"));

        asset.reserve(new BigDecimal("30"));

        assertThat(asset.getUsableSize()).isEqualByComparingTo("70");
        assertThat(asset.getSize()).isEqualByComparingTo("100");
    }

    @Test
    void release_increasesUsableSize() {
        Asset asset = new Asset("C001", "TRY", new BigDecimal("5000"));
        asset.reserve(new BigDecimal("1000"));

        asset.release(new BigDecimal("1000"));

        assertThat(asset.getUsableSize()).isEqualByComparingTo("5000");
    }

    @Test
    void reserve_throwsWhenInsufficientBalance() {
        Asset asset = new Asset("C001", "THYAO", new BigDecimal("10"));

        assertThatThrownBy(() -> asset.reserve(new BigDecimal("20")))
                .isInstanceOf(IllegalStateException.class);
    }
}
