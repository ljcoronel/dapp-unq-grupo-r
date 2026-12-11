package com.dappunq.service;

import org.springframework.stereotype.Service;

@Service
public class ScrapingServiceImpl implements ScrapingService {

    private final PlayerStatisticsSourceService source;
    private final PlayerStatisticsProcessorService processor;

    public ScrapingServiceImpl(PlayerStatisticsSourceService source, PlayerStatisticsProcessorService processor) {
        this.source = source;
        this.processor = processor;
    }

    @Override
    public void scrape(int numberOfPlayers) {
        processor.process(source.scrape(numberOfPlayers));
    }
}
