package com.dappunq.port.statistics;

import com.dappunq.model.statistics.PlayerStatistics;

import java.util.List;

public interface PlayerStatisticsProcessor {

    void process(List<PlayerStatistics> players);
}
