package com.locallife.platform.bootstrap;

import com.locallife.platform.coupon.CouponTemplate;
import com.locallife.platform.coupon.CouponTemplateRepository;
import com.locallife.platform.store.Store;
import com.locallife.platform.store.StoreRepository;
import com.locallife.platform.user.User;
import com.locallife.platform.user.UserRepository;
import com.locallife.platform.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MysqlBusinessSeeder {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final CouponTemplateRepository couponTemplateRepository;
    private final PasswordEncoder passwordEncoder;

    private record DemoMerchant(
            String email,
            String storeName,
            String storeDescription,
            String address,
            double latitude,
            double longitude,
            String couponName,
            String couponDescription,
            int discountCents,
            int stock
    ) {}

    private static final List<DemoMerchant> DEMO_MERCHANTS = List.of(
            new DemoMerchant(
                    "merchant@demo.com",
                    "示例鲜果店",
                    "同城30分钟达，满减活动详见优惠券。",
                    "示例市高新区科技园1号",
                    30.5,
                    104.0,
                    "新人立减券",
                    "全场通用，限时秒杀",
                    500,
                    100
            ),
            new DemoMerchant(
                    "merchant2@demo.com",
                    "老城烧烤铺",
                    "炭火现烤，夜宵档口营业至凌晨。",
                    "示例市老城区步行街88号",
                    30.52,
                    104.05,
                    "烧烤夜宵满减券",
                    "烧烤类订单满80元可用",
                    800,
                    80
            ),
            new DemoMerchant(
                    "merchant3@demo.com",
                    "鲜味火锅城",
                    "鸳鸯锅底，牛羊肉现切，包间可预订。",
                    "示例市锦江区春熙路200号",
                    30.48,
                    104.08,
                    "火锅双人券",
                    "指定套餐立减，周末可用",
                    1200,
                    50
            ),
            new DemoMerchant(
                    "merchant4@demo.com",
                    "轻食沙拉坊",
                    "低脂沙拉、全麦卷，适合健身与办公午餐。",
                    "示例市高新区天府三街66号",
                    30.51,
                    104.07,
                    "轻食健康券",
                    "沙拉与轻食满减",
                    600,
                    120
            ),
            new DemoMerchant(
                    "merchant5@demo.com",
                    "便民超市站",
                    "日用百货、饮料零食，支持到店自提与短距配送。",
                    "示例市成华区建设路120号",
                    30.49,
                    104.10,
                    "日用满减券",
                    "超市日用百货满减",
                    300,
                    200
            )
    );

    @Transactional(transactionManager = "mysqlTransactionManager")
    public List<Store> seedDemoData() {
        if (!userRepository.existsByEmail("user@demo.com")) {
            userRepository.save(User.builder()
                    .email("user@demo.com")
                    .passwordHash(passwordEncoder.encode("password123"))
                    .role(UserRole.USER)
                    .build());
        }

        List<Store> stores = new ArrayList<>();
        for (DemoMerchant d : DEMO_MERCHANTS) {
            User merchant = userRepository.findByEmail(d.email())
                    .orElseGet(() -> userRepository.save(User.builder()
                            .email(d.email())
                            .passwordHash(passwordEncoder.encode("password123"))
                            .role(UserRole.MERCHANT)
                            .build()));

            Store store = storeRepository.findFirstByOwnerUserIdOrderByIdAsc(merchant.getId())
                    .orElseGet(() -> storeRepository.save(Store.builder()
                            .ownerUserId(merchant.getId())
                            .name(d.storeName())
                            .description(d.storeDescription())
                            .address(d.address())
                            .latitude(d.latitude())
                            .longitude(d.longitude())
                            .build()));
            stores.add(store);

            if (!couponTemplateRepository.existsByName(d.couponName())) {
                couponTemplateRepository.save(CouponTemplate.builder()
                        .name(d.couponName())
                        .description(d.couponDescription())
                        .discountCents(d.discountCents())
                        .totalStock(d.stock())
                        .remainingStock(d.stock())
                        .startsAt(Instant.now().minus(1, ChronoUnit.DAYS))
                        .endsAt(Instant.now().plus(365, ChronoUnit.DAYS))
                        .build());
            }
        }
        return stores;
    }
}
