package com.dappunq.dto.order;

import com.dappunq.model.order.SaldoCreditos;

import java.math.BigDecimal;

public record SaldoCreditosResponse(BigDecimal disponibles, BigDecimal bloqueados) {
    public static SaldoCreditosResponse from(SaldoCreditos saldo) {
        return new SaldoCreditosResponse(saldo.getDisponibles(), saldo.getBloqueados());
    }
}
