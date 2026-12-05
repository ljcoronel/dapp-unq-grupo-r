package com.dappunq.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

public class RankingCacheErrorHandler implements CacheErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(RankingCacheErrorHandler.class);
    private static final String UNKNOWN = "<desconocida>";

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Error al obtener '{}' de la caché '{}': {}", key, cache == null ? UNKNOWN : cache.getName(), exception.getMessage());
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        log.warn("Error al guardar '{}' en la caché '{}': {}", key, cache == null ? UNKNOWN : cache.getName(), exception.getMessage());
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Error al evictar '{}' de la caché '{}': {}", key, cache == null ? UNKNOWN : cache.getName(), exception.getMessage());
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.warn("Error al limpiar la caché '{}': {}", cache == null ? UNKNOWN : cache.getName(), exception.getMessage());
    }
}
