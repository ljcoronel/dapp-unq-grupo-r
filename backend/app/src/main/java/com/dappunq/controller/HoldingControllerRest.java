package com.dappunq.controller;

import com.dappunq.controller.mapper.ValuationDtoMapper;
import com.dappunq.dto.order.OrdenResponse;
import com.dappunq.dto.portfolio.HoldingPortfolioResponse;
import com.dappunq.dto.portfolio.PortfolioResponse;
import com.dappunq.dto.valuation.HoldingResponse;
import com.dappunq.service.HoldingsValuationService;
import com.dappunq.service.order.ConsultarOrdenesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users/{usuarioId}")
public class HoldingControllerRest {

    private final HoldingsValuationService holdings;
    private final ValuationDtoMapper mapper;
    private final ConsultarOrdenesService orderService;

    public HoldingControllerRest(HoldingsValuationService holdings, ValuationDtoMapper mapper, ConsultarOrdenesService orderService) {
        this.holdings = holdings;
        this.mapper = mapper;
        this.orderService = orderService;
    }

    @GetMapping("/holdings")
    public List<HoldingResponse> holdings(@PathVariable Long usuarioId) {
        return holdings.list(usuarioId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/portfolio")
    public PortfolioResponse getPortfolio(@PathVariable Long usuarioId) {
        Map<Long, Double> preciosPromedio = orderService.precioPromedioCompraPorJugador(usuarioId);
        List<HoldingPortfolioResponse> holdingsList = holdings.list(usuarioId).stream()
                .map(holding -> {
                    HoldingResponse holdingResponse = mapper.toResponse(holding);
                    return new HoldingPortfolioResponse(holdingResponse,
                            preciosPromedio.get(holdingResponse.jugadorId()));
                })
                .toList();
        int valorActual = holdings.valorActual(usuarioId);
        List<OrdenResponse> ordenes = orderService.ejecutadas(usuarioId).stream()
                .map(OrdenResponse::from)
                .toList();
        return new PortfolioResponse(holdingsList, valorActual, ordenes);
    }




}
