package com.brokerage.service;

import com.brokerage.domain.Asset;
import com.brokerage.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository assetRepository;

    public AssetService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    @Transactional(readOnly = true)
    public List<Asset> listAssets(String customerId) {
        return assetRepository.findByCustomerId(customerId);
    }
}
