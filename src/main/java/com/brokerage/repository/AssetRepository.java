package com.brokerage.repository;

import com.brokerage.domain.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    List<Asset> findByCustomerId(String customerId);

    @Modifying
    @Query("""
            UPDATE Asset a SET a.usableSize = a.usableSize - :amount
            WHERE a.customerId = :customerId AND a.assetName = :assetName
              AND a.usableSize >= :amount
            """)
    int reserveUsableSize(@Param("customerId") String customerId,
                          @Param("assetName") String assetName,
                          @Param("amount") BigDecimal amount);

    @Modifying
    @Query("""
            UPDATE Asset a SET a.usableSize = a.usableSize + :amount
            WHERE a.customerId = :customerId AND a.assetName = :assetName
            """)
    int releaseUsableSize(@Param("customerId") String customerId,
                          @Param("assetName") String assetName,
                          @Param("amount") BigDecimal amount);
}
