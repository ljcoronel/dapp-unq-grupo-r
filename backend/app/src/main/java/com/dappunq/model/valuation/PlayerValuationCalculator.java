package com.dappunq.model.valuation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class PlayerValuationCalculator {

    public static final BigDecimal FACTOR_ESCALA = BigDecimal.valueOf(2);

    public NormalizationContext buildNormalizationContext(List<PlayerSnapshot> snapshot) {
        Map<Metric, NormalizationRange> ranges = new EnumMap<>(Metric.class);
        if (snapshot == null || snapshot.isEmpty()) {
            return new NormalizationContext(ranges);
        }

        for (Metric metric : Metric.values()) {
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for (PlayerSnapshot player : snapshot) {
                double value = value(player, metric);
                min = Math.min(min, value);
                max = Math.max(max, value);
            }
            ranges.put(metric, new NormalizationRange(
                    metric,
                    BigDecimal.valueOf(min),
                    BigDecimal.valueOf(max)
            ));
        }
        return new NormalizationContext(ranges);
    }

    public BigDecimal calculate(PlayerSnapshot p, StrategyConfig c, NormalizationContext context,
                                BigDecimal valorBase) {
        if (valorBase != null && valorBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValuationDomainException("El valor base no puede ser negativo");
        }

        BigDecimal scaled = calculateRaw(p, c, context).multiply(FACTOR_ESCALA);
        BigDecimal total = (valorBase != null) ? valorBase.add(scaled) : scaled;
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRaw(PlayerSnapshot p, StrategyConfig c, NormalizationContext context) {
        if (p == null || context == null || context.isEmpty() || c == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal result = BigDecimal.ZERO;
        for (var e : c.weights().entrySet()) {
            Metric m = e.getKey();
            NormalizationRange range = context.ranges().get(m);
            double n;
            if (isMissing(p, m) || range == null
                    || range.maximum().compareTo(range.minimum()) <= 0) {
                n = 0.0;
            } else {
                double minimum = range.minimum().doubleValue();
                double maximum = range.maximum().doubleValue();
                n = (value(p, m) - minimum) / (maximum - minimum);
                n = Math.clamp(n, 0.0, 1.0);
            }
            BigDecimal weight = e.getValue().divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP);
            result = result.add(weight.multiply(BigDecimal.valueOf(n)));
        }

        if (c.tipo() == StrategyType.ESTRATEGIA_B && "Defender".equals(p.getPosition())) {
            result = result.add(BigDecimal.valueOf(0.05));
        }

        return result;
    }

    private boolean isMissing(PlayerSnapshot p, Metric m) {
        if (p == null) return true;
        return switch (m) {
            case GOALS -> p.getGoals() == null;
            case ASSISTS -> p.getAssists() == null;
            case PASS_SUCCESS_PERCENTAGE -> p.getPassSuccessPercentage() == null;
            case AERIALS_WON -> p.getAerialsWon() == null;
            case TIMES_MAN_OF_THE_MATCH -> p.getTimesManOfTheMatch() == null;
            case MINUTES_PLAYED -> p.getMinutesPlayed() == null;
            case APPEARANCES -> p.getAppearances() == null;
            case POSITION -> p.getPosition() == null;
        };
    }

    private double value(PlayerSnapshot p, Metric m) {
        if (p == null) return 0.0;
        return switch (m) {
            case GOALS -> nz(p.getGoals());
            case ASSISTS -> nz(p.getAssists());
            case PASS_SUCCESS_PERCENTAGE -> nz(p.getPassSuccessPercentage());
            case AERIALS_WON -> nz(p.getAerialsWon());
            case TIMES_MAN_OF_THE_MATCH -> nz(p.getTimesManOfTheMatch());
            case MINUTES_PLAYED -> nz(p.getMinutesPlayed());
            case APPEARANCES -> nz(p.getAppearances());
            case POSITION -> "Defender".equals(p.getPosition()) ? 1.0 : 0.0;
        };
    }

    private double nz(Number n) {
        return n == null ? 0.0 : n.doubleValue();
    }
}
