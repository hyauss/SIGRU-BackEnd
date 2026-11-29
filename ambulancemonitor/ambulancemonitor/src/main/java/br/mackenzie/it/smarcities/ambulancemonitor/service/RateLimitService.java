package br.mackenzie.it.smarcities.ambulancemonitor.service;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

@Service
public class RateLimitService {

    private final Cache<String, Bucket> ipBuckets = Caffeine.newBuilder()
            .expireAfterAccess(10, TimeUnit.MINUTES)
            .maximumSize(10000)
            .build();

    private final Cache<String, Bucket> userBuckets = Caffeine.newBuilder()
            .expireAfterAccess(10, TimeUnit.MINUTES)
            .maximumSize(10000)
            .build();

    private Bucket createIpBucket() {
        Bandwidth limit = Bandwidth.simple(30, Duration.ofMinutes(2));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    private Bucket createUserBucket() {
        Bandwidth limit = Bandwidth.simple(5, Duration.ofMinutes(1));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    public Bucket resolveIpBucket(String ip) {

        Bucket bucket = ipBuckets.getIfPresent(ip);

        if (bucket == null) {
            bucket = createIpBucket();
            ipBuckets.put(ip, bucket);
        }

        return bucket;
    }

    public Bucket resolveUserBucket(String email) {

        Bucket bucket = userBuckets.getIfPresent(email);

        if (bucket == null) {
            bucket = createUserBucket();
            userBuckets.put(email, bucket);
        }

        return bucket;
    }
}