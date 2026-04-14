package com.locallife.platform.store.dto;

public record StoreResponse(
        Long id,
        Long ownerUserId,
        String name,
        String description,
        String address,
        Double latitude,
        Double longitude
) {
}
