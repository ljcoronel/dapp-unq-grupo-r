package com.dappunq.service;

import com.dappunq.model.statistics.PlayerStatistics;

import java.util.List;

public interface PlayerStatisticsProcessorService {

    void process(List<PlayerStatistics> players);
}
