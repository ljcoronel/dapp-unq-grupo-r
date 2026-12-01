package com.dappunq.config;

import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Bean
    public RankingCacheErrorHandler rankingCacheErrorHandler() {
        return new RankingCacheErrorHandler();
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return rankingCacheErrorHandler();
    }
}
