package com.locallife.platform.coupon.dto;

import java.time.Instant;

public record CouponTemplateResponse(
        Long id,
        String name,
        String description,
        int discountCents,
        int remainingStock,
        Instant startsAt,
        Instant endsAt
) {
}
