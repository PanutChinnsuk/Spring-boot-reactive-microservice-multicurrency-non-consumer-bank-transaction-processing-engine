package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting;

import com.github.benmanes.caffeine.cache.AsyncCache;
import com.panut.centralbanking.appcore.exceptions.RateLimtExceeded;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.caffeine.CaffeineBucketCache;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.config.BucketConfig;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionHealthService;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.distributed.proxy.AsyncProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class RateLimitingService {
    private final BucketConfig bucketConfig;
    private final CaffeineBucketCache caffeineBucketCache;
    private final LettuceBasedProxyManager<String> bucketManager;
    private AtomicReference<AsyncProxyManager<String>> asyncBucketManager =
            new AtomicReference<>();
    private final AsyncCache<String, Bucket> asyncApiCache;
    private final RedisConnectionHealthService connectionHealthService;

    public RateLimitingService(BucketConfig bucketConfig,
                               CaffeineBucketCache caffeineBucketCache,
                               @Lazy LettuceBasedProxyManager<String> bucketProxyManager,
                               AsyncCache<String, Bucket> asyncApiCache,
                               RedisConnectionHealthService connectionHealthService) {
        this.bucketConfig = bucketConfig;
        this.caffeineBucketCache = caffeineBucketCache;
        this.bucketManager = bucketProxyManager;
        this.asyncApiCache = asyncApiCache;
        this.connectionHealthService = connectionHealthService;
    }


    private Mono<Boolean> fallback(final String key) {
        return Mono.fromFuture(asyncApiCache
                .get(key, load ->
                        bucketConfig.caffeineApiBucket())
                .thenApply(a -> a.tryConsume(1)));
    }

    private AsyncProxyManager<String> initAsyncProxyManager() {
        var asyncManager = this.asyncBucketManager.get();

        if (asyncManager != null)
            return asyncManager;

        this.asyncBucketManager
                .compareAndSet(null, bucketManager.asAsync());

        return this.asyncBucketManager.get();
    }

    public Mono<Void> rateLimit(final String key) {
        return connectionHealthService.isDuringConnectionFailureStartMono()
                .flatMap(duringFailure -> {
                    if (duringFailure) {
                        return fallback(key);
                    }

                    return Mono.fromFuture(initAsyncProxyManager()
                            .builder()
                            .build(key, bucketConfig.redisApiBucket())
                            .tryConsume(1))
                            .onErrorResume(error -> {
                                log.info("Failed to rate limit via redis, {}",
                                        error.getLocalizedMessage());

                                return fallback(key);
                            });
                })
                .map(success -> {
                    if (!success)
                        throw new RateLimtExceeded("Rate limit exceeded.");

                    return success;
                }).then();
    }

}
