package com.example.core_ledger.config.ratelimiter;


import com.example.core_ledger.config.ratelimiter.services.RateLimiterService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiterFilter extends OncePerRequestFilter {

    private final  RateLimiterService rateLimiterService;
    private final Map<String, Bucket> ipBucket;


    public RateLimiterFilter( RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
        this.ipBucket=rateLimiterService.createMap();
    }

    //define bucket creation method
    Bucket createBucket() {
        return Bucket.builder().addLimit(limit -> limit.capacity(5).refillGreedy(1, Duration.ofMinutes(1))).build();
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    String ipAddress= request.getRemoteAddr();
    Bucket bucket= ipBucket.computeIfAbsent(ipAddress,key->createBucket());

    if(bucket.tryConsume(1)){
        filterChain.doFilter(request,response);
    }else{
        response.setStatus(429);
        response.setContentType("application/json");
        response.getWriter().write("""
                {
                "message": "Too Many Requests",
              
                "status": "429",
                }
                """);
    }
    }

    }

