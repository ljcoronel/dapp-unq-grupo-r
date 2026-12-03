package com.dappunq.model.valuation;

import java.util.Set;

public enum Metric {
    GOALS, ASSISTS, PASS_SUCCESS_PERCENTAGE, AERIALS_WON, TIMES_MAN_OF_THE_MATCH, MINUTES_PLAYED, APPEARANCES, POSITION;

    public static Set<Metric> metricsForStrategyA() {
        return Set.of(GOALS, ASSISTS, PASS_SUCCESS_PERCENTAGE, AERIALS_WON, TIMES_MAN_OF_THE_MATCH);
    }

    public static Set<Metric> metricsForStrategyB() {
        return Set.of(PASS_SUCCESS_PERCENTAGE, AERIALS_WON, MINUTES_PLAYED, APPEARANCES);
    }
}
