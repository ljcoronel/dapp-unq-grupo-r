package com.dappunq.service;

import com.dappunq.model.statistics.PlayerStatistics;
import com.dappunq.port.statistics.PlayerStatisticsProcessor;
import com.dappunq.port.statistics.PlayerStatisticsSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ScrapingServiceImplTest {

    @Test
    void scrapesThenProcessesProviderNeutralStatistics() {
        PlayerStatisticsSource source = mock(PlayerStatisticsSource.class);
        PlayerStatisticsProcessor processor = mock(PlayerStatisticsProcessor.class);
        List<PlayerStatistics> statistics = List.of(
            new PlayerStatistics(1L, "Player", 2L, "Team", 3L, "League", "Country",
                24, 180, 75, "Forward", 10, 900, 2, 1, 1f, 0f, 1.5f, 80f, 2f, 1)
        );
        when(source.scrape(25)).thenReturn(statistics);
        ScrapingService service = new ScrapingServiceImpl(source, processor);

        service.scrape(25);

        var inOrder = inOrder(source, processor);
        inOrder.verify(source).scrape(25);
        inOrder.verify(processor).process(statistics);
        verifyNoMoreInteractions(source, processor);
    }
}
