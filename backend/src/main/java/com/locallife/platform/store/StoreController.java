package com.locallife.platform.store;

import com.locallife.platform.ratelimit.SlidingWindowRateLimit;
import com.locallife.platform.security.PlatformUserDetails;
import com.locallife.platform.store.dto.StoreCreateRequest;
import com.locallife.platform.store.dto.StoreResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @GetMapping
    @SlidingWindowRateLimit(maxRequests = 120, windowSeconds = 60)
    public List<StoreResponse> list() {
        return storeService.list();
    }

    @GetMapping("/{id}")
    @SlidingWindowRateLimit(maxRequests = 300, windowSeconds = 60)
    public StoreResponse get(@PathVariable Long id) {
        return storeService.get(id);
    }

    @PostMapping
    public StoreResponse create(
            @AuthenticationPrincipal PlatformUserDetails principal,
            @Valid @RequestBody StoreCreateRequest request
    ) {
        return storeService.create(principal, request);
    }
}
