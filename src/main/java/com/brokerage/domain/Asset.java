package com.brokerage.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "assets", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"customer_id", "asset_name"})
})
public class Asset {

    public static final String TRY = "TRY";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "asset_name", nullable = false)
    private String assetName;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal size;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal usableSize;

    protected Asset() {
    }

    public Asset(String customerId, String assetName, BigDecimal size) {
        this.customerId = customerId;
        this.assetName = assetName;
        this.size = size;
        this.usableSize = size;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getAssetName() {
        return assetName;
    }

    public BigDecimal getSize() {
        return size;
    }

    public BigDecimal getUsableSize() {
        return usableSize;
    }

    public void reserve(BigDecimal amount) {
        if (usableSize.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient usable balance");
        }
        usableSize = usableSize.subtract(amount);
    }

    public void release(BigDecimal amount) {
        usableSize = usableSize.add(amount);
    }
}
