package com.example.core_ledger.config.ratelimiter.services;


import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    //create concurrent map
   public Map<String,Bucket> createMap(){
       return  new ConcurrentHashMap<>();
   }

   //create Bucket
    public Bucket createBucket(Long tokenCapacity,Long tokenRefill,Long milliseconds){
      return Bucket.builder().addLimit(limit->limit.capacity(tokenCapacity).refillGreedy(tokenRefill, Duration.ofMillis(milliseconds))).build();
    }


}
