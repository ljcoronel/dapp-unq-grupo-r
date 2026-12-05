package com.dappunq.config;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RankingCacheScheduler {

    @CacheEvict(cacheNames = "playersRankingCache", allEntries = true)
    @Scheduled(cron = "0 0 13 * * TUE", zone = "${app.scheduling.zone:America/Argentina/Buenos_Aires}")
    public void evictRankingCache() {
        // Intentionally empty: cache eviction is performed via Spring's @CacheEvict AOP proxy
    }
}
