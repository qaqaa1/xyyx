package com.locallife.platform.coupon;

import com.locallife.platform.common.cache.TwoLevelCacheService;
import com.locallife.platform.coupon.dto.CouponTemplateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponQueryService {

    private final CouponTemplateRepository couponTemplateRepository;
    private final TwoLevelCacheService twoLevelCacheService;

    @Transactional(readOnly = true)
    public List<CouponTemplateResponse> listTemplates() {
        return twoLevelCacheService.getCouponTemplates(() ->
                couponTemplateRepository.findAll().stream()
                        .map(t -> new CouponTemplateResponse(
                                t.getId(),
                                t.getName(),
                                t.getDescription(),
                                t.getDiscountCents(),
                                t.getRemainingStock(),
                                t.getStartsAt(),
                                t.getEndsAt()
                        ))
                        .toList()
        );
    }
}
