package com.dappunq.dto.valuation;

import com.dappunq.model.valuation.StrategyStatus;
import com.dappunq.model.valuation.StrategyType;
import com.dappunq.model.valuation.Metric;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record StrategyStateResponse(
        StrategyType estrategia,
        Map<Metric, BigDecimal> pesos,
        StrategyStatus estado,
        Instant vigenteDesde,
        StrategyConfigDto actual,
        StrategyConfigDto pendiente
) {
    public StrategyStateResponse(StrategyType estrategia, Map<Metric, BigDecimal> pesos, StrategyStatus estado, Instant vigenteDesde) {
        this(
                estrategia,
                pesos,
                estado,
                vigenteDesde,
                estrategia != null ? new StrategyConfigDto(estrategia, pesos, vigenteDesde) : null,
                null
        );
    }

    public StrategyStateResponse(StrategyStatus estado, StrategyConfigDto actual, StrategyConfigDto pendiente) {
        this(resolveConfig(actual, pendiente), estado, actual, pendiente);
    }

    private StrategyStateResponse(
        StrategyConfigDto source,
        StrategyStatus estado,
        StrategyConfigDto actual,
        StrategyConfigDto pendiente
    ) {
        this(
            source != null ? source.estrategia() : null,
            source != null ? source.pesos() : null,
            estado,
            source != null ? source.vigenteDesde() : null,
            actual,
            pendiente
        );
    }

    private static StrategyConfigDto resolveConfig(StrategyConfigDto actual, StrategyConfigDto pendiente) {
        return actual != null ? actual : pendiente;
    }
}
