package com.dappunq.dto.portfolio;

import com.dappunq.dto.valuation.HoldingResponse;

import java.math.BigDecimal;

public record HoldingPortfolioResponse(HoldingResponse holding, Double precioPromedioCompra,
                                       BigDecimal gananciaPerdida) {}
