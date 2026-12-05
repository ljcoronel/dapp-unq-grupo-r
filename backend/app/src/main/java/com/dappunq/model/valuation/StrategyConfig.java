package com.dappunq.model.valuation;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

public record StrategyConfig(StrategyType tipo, Map<Metric, BigDecimal> weights) {

    public StrategyConfig {
        weights = Map.copyOf(weights);
        validate(tipo, weights);
    }

    public void validate() {
        validate(tipo, weights);
    }

    private static void validate(StrategyType strategy, Map<Metric, BigDecimal> weights) {
        Set<Metric> required = strategy == StrategyType.ESTRATEGIA_A
                ? Metric.metricsForStrategyA()
                : Metric.metricsForStrategyB();

        if (!weights.keySet().equals(required)) {
            throw ValuationDomainException.invalidWeights("metricas requeridas incompletas");
        }

        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal v : weights.values()) {
            if (v == null || v.signum() < 0) {
                throw ValuationDomainException.invalidWeights("no negativos");
            }
            sum = sum.add(v);
        }

        if (sum.compareTo(strategy == StrategyType.ESTRATEGIA_B ? BigDecimal.valueOf(95) : BigDecimal.valueOf(100)) != 0) {
            throw ValuationDomainException.invalidWeights("la suma debe ser " + BigDecimal.valueOf(strategy == StrategyType.ESTRATEGIA_B ? 95 : 100));
        }
    }
}
