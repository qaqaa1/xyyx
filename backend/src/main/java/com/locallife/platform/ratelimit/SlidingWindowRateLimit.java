package com.locallife.platform.ratelimit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 滑动窗口限流（Redis），按客户端 IP 或登录用户区分，见 {@link RateLimitAspect}。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SlidingWindowRateLimit {

    /** 窗口内最大请求数 */
    int maxRequests() default 60;

    /** 窗口长度（秒） */
    int windowSeconds() default 60;
}
