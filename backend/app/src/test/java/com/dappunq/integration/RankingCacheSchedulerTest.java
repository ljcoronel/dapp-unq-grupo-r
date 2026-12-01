package com.dappunq.integration;

import com.dappunq.config.RankingCacheScheduler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringJUnitConfig(classes = RankingCacheSchedulerTest.TestConfig.class)
class RankingCacheSchedulerTest {
    @Autowired
    private RankingCacheScheduler scheduler;

    @Autowired
    private CacheManager cacheManager;

    @AfterEach
    void limpiar() {
        cacheManager.getCache("playersRankingCache").clear();
    }

    @Test
    void cronApuntaAlMartesALas13Horas() {
        var cron = CronExpression.parse("0 0 13 * * TUE");
        var desde = ZonedDateTime.of(2026, 12, 1, 12, 0, 0, 0,
                ZoneId.of("America/Argentina/Buenos_Aires"));
        var siguiente = cron.next(desde);

        assertEquals(DayOfWeek.TUESDAY, siguiente.getDayOfWeek());
        assertEquals(13, siguiente.getHour());
        assertEquals(0, siguiente.getMinute());
    }

    @Test
    void proxySpringEvictaTodasLasEntradas() {
        var cache = cacheManager.getCache("playersRankingCache");
        assertNotNull(cache);
        cache.put("uno", "valor");
        cache.put("dos", "valor");

        scheduler.evictRankingCache();

        assertNull(cache.get("uno"));
        assertNull(cache.get("dos"));
    }

    @EnableCaching
    @Import(RankingCacheScheduler.class)
    static class TestConfig {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager("playersRankingCache");
        }
    }
}
