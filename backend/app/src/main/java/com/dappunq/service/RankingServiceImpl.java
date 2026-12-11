package com.dappunq.service;

import com.dappunq.model.ranking.RankingFiltros;
import com.dappunq.model.ranking.RankingPagina;
import com.dappunq.persistence.RankingRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class RankingServiceImpl implements RankingService {
    private final RankingRepository rankingRepository;

    public RankingServiceImpl(RankingRepository rankingRepository) {
        this.rankingRepository = rankingRepository;
    }

    @Override
    @Cacheable(cacheNames = "playersRankingCache", keyGenerator = "rankingCacheKeyGenerator", unless = "#result == null")
    public RankingPagina consultar(RankingFiltros filtros) {
        if (filtros == null) {
            throw new IllegalArgumentException("Los filtros del ranking son obligatorios");
        }
        return rankingRepository.buscar(filtros);
    }
}
