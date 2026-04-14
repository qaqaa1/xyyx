package com.locallife.platform.coupon;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponTemplateRepository extends JpaRepository<CouponTemplate, Long> {

    boolean existsByName(String name);
}
