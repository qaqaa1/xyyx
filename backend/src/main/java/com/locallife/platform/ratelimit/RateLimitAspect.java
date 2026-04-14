package com.locallife.platform.ratelimit;

import com.locallife.platform.common.ApiException;
import com.locallife.platform.security.PlatformUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitAspect {

    private final SlidingWindowRateLimiter rateLimiter;

    @Around("@annotation(limit)")
    public Object around(ProceedingJoinPoint pjp, SlidingWindowRateLimit limit) throws Throwable {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return pjp.proceed();
        }
        HttpServletRequest req = attrs.getRequest();
        String key = buildKey(req);
        if (!rateLimiter.tryAcquire(key, limit.maxRequests(), limit.windowSeconds())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "请求过于频繁，请稍后再试");
        }
        return pjp.proceed();
    }

    private String buildKey(HttpServletRequest req) {
        String uri = req.getMethod() + ":" + req.getRequestURI();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof PlatformUserDetails p) {
            return "u:" + p.user().getId() + ":" + uri;
        }
        return "ip:" + clientIp(req) + ":" + uri;
    }

    private static String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return req.getRemoteAddr() != null ? req.getRemoteAddr() : "unknown";
    }
}
