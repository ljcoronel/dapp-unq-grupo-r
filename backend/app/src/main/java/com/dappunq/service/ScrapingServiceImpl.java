package com.dappunq.service;

import com.dappunq.port.statistics.PlayerStatisticsProcessor;
import com.dappunq.port.statistics.PlayerStatisticsSource;
import org.springframework.stereotype.Service;

@Service
public class ScrapingServiceImpl implements ScrapingService {

    private final PlayerStatisticsSource source;
    private final PlayerStatisticsProcessor processor;

    public ScrapingServiceImpl(PlayerStatisticsSource source, PlayerStatisticsProcessor processor) {
        this.source = source;
        this.processor = processor;
    }

    @Override
    public void scrape(int numberOfPlayers) {
        processor.process(source.scrape(numberOfPlayers));
    }
}
