package com.dappunq.config;

import com.dappunq.model.valuation.Metric;
import org.springframework.boot.test.context.TestConfiguration;
import java.math.BigDecimal;
import java.util.Map;

@TestConfiguration
public class ValuationTestDataConfig {
    public static final int TOKENS_INICIALES = 100;
    public static final BigDecimal VALOR_INICIAL = BigDecimal.ZERO.setScale(2);

    public static Map<Metric, BigDecimal> estrategiaA() {
        return Map.of(Metric.GOALS, BigDecimal.valueOf(30), Metric.ASSISTS, BigDecimal.valueOf(25),
                Metric.PASS_SUCCESS_PERCENTAGE, BigDecimal.valueOf(15), Metric.AERIALS_WON, BigDecimal.valueOf(15),
                Metric.TIMES_MAN_OF_THE_MATCH, BigDecimal.valueOf(15));
    }

    public static Map<Metric, BigDecimal> estrategiaB() {
        return Map.of(Metric.PASS_SUCCESS_PERCENTAGE, BigDecimal.valueOf(35), Metric.AERIALS_WON, BigDecimal.valueOf(20),
                Metric.MINUTES_PLAYED, BigDecimal.valueOf(20), Metric.APPEARANCES, BigDecimal.valueOf(20));
    }
}
