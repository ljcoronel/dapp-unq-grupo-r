package com.dappunq.dto.portfolio;

import com.dappunq.dto.order.OrdenResponse;

import java.util.List;

public record PortfolioResponse(List<HoldingPortfolioResponse> tenencias, int valorActual,
                                List<OrdenResponse> historialOperaciones) {}
