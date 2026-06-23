package br.mackenzie.it.smarcities.ambulancemonitor.service;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Service
public class LoginDelayService {

    private final Cache<String, Integer> attempts = Caffeine.newBuilder()
            .expireAfterAccess(15, TimeUnit.MINUTES)
            .maximumSize(10000)
            .build();

    public void applyDelay(String key) {

        int count = attempts.getIfPresent(key) == null ? 0 : attempts.getIfPresent(key);

        long delay = switch (count) {
            case 0,1 -> 0;
            case 2 -> 1000;
            case 3 -> 2000;
            case 4 -> 5000;
            default -> 10000;
        };

        try {
            Thread.sleep(delay);
        } catch (InterruptedException ignored) {}
    }

    public void registerFailure(String key) {

        Integer count = attempts.getIfPresent(key);

        if (count == null) {
            attempts.put(key, 1);
        } else {
            attempts.put(key, count + 1);
        }
    }

    public void registerSuccess(String key) {
        attempts.invalidate(key);
    }
}