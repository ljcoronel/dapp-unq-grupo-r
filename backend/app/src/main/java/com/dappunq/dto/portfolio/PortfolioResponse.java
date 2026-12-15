package com.dappunq.dto.portfolio;

import com.dappunq.dto.order.OrdenResponse;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioResponse(List<HoldingPortfolioResponse> tenencias, BigDecimal valorActual,
                                List<OrdenResponse> historialOperaciones) {}
