package com.locallife.platform.store;

import com.locallife.platform.common.ApiException;
import com.locallife.platform.common.cache.TwoLevelCacheService;
import com.locallife.platform.security.PlatformUserDetails;
import com.locallife.platform.store.dto.StoreCreateRequest;
import com.locallife.platform.store.dto.StoreResponse;
import com.locallife.platform.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final TwoLevelCacheService twoLevelCacheService;

    @Transactional(readOnly = true)
    public List<StoreResponse> list() {
        return twoLevelCacheService.getStoreList(() ->
                storeRepository.findTop100ByOrderByIdAsc().stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public StoreResponse get(Long id) {
        Store s = storeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store not found"));
        return toResponse(s);
    }

    @Transactional
    public StoreResponse create(PlatformUserDetails principal, StoreCreateRequest req) {
        if (principal.user().getRole() != UserRole.MERCHANT && principal.user().getRole() != UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Merchant role required");
        }
        Store s = Store.builder()
                .ownerUserId(principal.user().getId())
                .name(req.name())
                .description(req.description())
                .address(req.address())
                .latitude(req.latitude())
                .longitude(req.longitude())
                .build();
        storeRepository.save(s);
        twoLevelCacheService.evictStoreList();
        return toResponse(s);
    }

    private StoreResponse toResponse(Store s) {
        return new StoreResponse(
                s.getId(),
                s.getOwnerUserId(),
                s.getName(),
                s.getDescription(),
                s.getAddress(),
                s.getLatitude(),
                s.getLongitude()
        );
    }
}
