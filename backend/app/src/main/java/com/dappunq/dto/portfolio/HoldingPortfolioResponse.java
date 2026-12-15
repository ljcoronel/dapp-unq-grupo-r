package com.dappunq.dto.portfolio;

import com.dappunq.dto.valuation.HoldingResponse;

public record HoldingPortfolioResponse(HoldingResponse holding, Double precioPromedioCompra) {}
