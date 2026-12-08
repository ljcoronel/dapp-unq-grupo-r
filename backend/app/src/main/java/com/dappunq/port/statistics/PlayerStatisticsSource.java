package com.dappunq.port.statistics;

import com.dappunq.model.statistics.PlayerStatistics;

import java.util.List;

public interface PlayerStatisticsSource {

    List<PlayerStatistics> scrape(int numberOfPlayers);
}
