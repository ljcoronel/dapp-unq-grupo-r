package com.dappunq.e2e;

import com.dappunq.controller.PlayerControllerRest;
import com.dappunq.controller.mapper.RankingDtoMapper;
import com.dappunq.controller.mapper.ValuationDtoMapper;
import com.dappunq.exception.GlobalExceptionHandler;
import com.dappunq.model.ranking.RankingFiltros;
import com.dappunq.model.ranking.RankingPagina;
import com.dappunq.service.PlayerService;
import com.dappunq.service.RankingService;
import com.dappunq.service.ValuationService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RankingCacheControllerE2ETest {
    private MockMvc mockMvc(RankingService rankingService) {
        return MockMvcBuilders.standaloneSetup(new PlayerControllerRest(
                        mock(PlayerService.class),
                        mock(ValuationService.class),
                        mock(ValuationDtoMapper.class),
                        rankingService,
                        new RankingDtoMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void devuelvePaginaVaciaValida() throws Exception {
        var rankingService = mock(RankingService.class);
        when(rankingService.consultar(any(RankingFiltros.class)))
                .thenReturn(new RankingPagina(List.of(), 0, 1, 20));

        mockMvc(rankingService).perform(get("/players/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void rechazaPaginaInvalidaSinConsultarServicio() throws Exception {
        mockMvc(mock(RankingService.class)).perform(get("/players/ranking?page=0"))
                .andExpect(status().isBadRequest());
    }
}
