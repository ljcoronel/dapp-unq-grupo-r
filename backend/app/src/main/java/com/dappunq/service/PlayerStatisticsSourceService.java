package com.dappunq.service;

import com.dappunq.model.statistics.PlayerStatistics;

import java.util.List;

public interface PlayerStatisticsSourceService {

    List<PlayerStatistics> scrape(int numberOfPlayers);
}
