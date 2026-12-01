package com.dappunq.integration;

import com.dappunq.config.RankingCacheErrorHandler;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCache;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class RankingCacheFallbackTest {
    private final RankingCacheErrorHandler handler = new RankingCacheErrorHandler();
    private final Cache cache = new ConcurrentMapCache("playersRankingCache");

    @Test
    void evictClearNoPropaganExcepciones() {
        var error = new RuntimeException("cache no disponible");
        assertDoesNotThrow(() -> handler.handleCacheEvictError(error, cache, "clave"));
        assertDoesNotThrow(() -> handler.handleCacheClearError(error, cache));
    }
}
