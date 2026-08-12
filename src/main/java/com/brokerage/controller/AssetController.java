package com.brokerage.controller;

import com.brokerage.dto.AssetResponse;
import com.brokerage.service.AssetService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public List<AssetResponse> listAssets(@RequestParam String customerId) {
        return assetService.listAssets(customerId)
                .stream()
                .map(AssetResponse::from)
                .toList();
    }
}
