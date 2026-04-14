package com.locallife.platform.coupon;

import com.locallife.platform.coupon.dto.CouponTemplateResponse;
import com.locallife.platform.ratelimit.SlidingWindowRateLimit;
import com.locallife.platform.security.PlatformUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponQueryService couponQueryService;
    private final SeckillService seckillService;

    @GetMapping("/templates")
    @SlidingWindowRateLimit(maxRequests = 120, windowSeconds = 60)
    public List<CouponTemplateResponse> templates() {
        return couponQueryService.listTemplates();
    }

    @PostMapping("/seckill/{templateId}/claim")
    @SlidingWindowRateLimit(maxRequests = 30, windowSeconds = 60)
    public void claim(
            @AuthenticationPrincipal PlatformUserDetails principal,
            @PathVariable Long templateId
    ) {
        seckillService.claim(principal.user().getId(), templateId);
    }
}
