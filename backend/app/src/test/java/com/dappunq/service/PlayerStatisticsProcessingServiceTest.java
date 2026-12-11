package com.dappunq.service;

import com.dappunq.model.statistics.PlayerStatistics;
import com.dappunq.persistence.entities.LeagueEntity;
import com.dappunq.persistence.LeagueRepository;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.entities.TeamEntity;
import com.dappunq.persistence.TeamRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerStatisticsProcessingServiceTest {

    private final LeagueRepository leagueRepository = mock(LeagueRepository.class);
    private final TeamRepository teamRepository = mock(TeamRepository.class);
    private final PlayerRepository playerRepository = mock(PlayerRepository.class);
    private final PlayerStatisticsProcessingServiceImpl service =
        new PlayerStatisticsProcessingServiceImpl(leagueRepository, teamRepository, playerRepository);

    @Test
    void mapsProviderNeutralStatisticsToEntitiesAndPersistsCatalog() {
        when(leagueRepository.findByExternalIdIn(Set.of(3L))).thenReturn(List.of());
        when(teamRepository.findByExternalIdIn(Set.of(2L))).thenReturn(List.of());
        when(playerRepository.findByExternalIdIn(Set.of(1L))).thenReturn(List.of());

        service.process(List.of(statistics()));

        ArgumentCaptor<Iterable<PlayerEntity>> players = ArgumentCaptor.captor();
        verify(playerRepository).saveAll(players.capture());
        PlayerEntity player = players.getValue().iterator().next();
        assertThat(player.getExternalId()).isEqualTo(1L);
        assertThat(player.getName()).isEqualTo("Player");
        assertThat(player.getTeam().getExternalId()).isEqualTo(2L);
        assertThat(player.getLeague().getExternalId()).isEqualTo(3L);
        assertThat(player.getYellowCards()).isEqualTo(2);
        assertThat(player.getRedCards()).isEqualTo(1);
        assertThat(player.getAvgShotsPerGame()).isEqualTo(1.5f);
        assertThat(player.getPassSuccessPercentage()).isEqualTo(80.9f);
        assertThat(player.getAerialsWon()).isEqualTo(2.3f);

        ArgumentCaptor<Iterable<LeagueEntity>> leagues = ArgumentCaptor.captor();
        verify(leagueRepository).saveAll(leagues.capture());
        assertThat(leagues.getValue()).singleElement()
            .satisfies(league -> {
                assertThat(league.getName()).isEqualTo("League");
                assertThat(league.getCountry()).isEqualTo("Country");
            });

        ArgumentCaptor<Iterable<TeamEntity>> teams = ArgumentCaptor.captor();
        verify(teamRepository).saveAll(teams.capture());
        assertThat(teams.getValue()).singleElement()
            .satisfies(team -> assertThat(team.getName()).isEqualTo("Team"));
    }

    @Test
    void updatesExistingEntitiesInsteadOfAddingDuplicates() {
        LeagueEntity league = new LeagueEntity(3L, "Old League", "Old Country");
        TeamEntity team = new TeamEntity(2L, "Old Team");
        PlayerEntity player = new PlayerEntity(1L, "Old Player", team, league,
            20, 170, 65, "Defender", 5, 400, 0, 0, 0, 0, 0f, 0f, 0f, 0);
        when(leagueRepository.findByExternalIdIn(Set.of(3L))).thenReturn(List.of(league));
        when(teamRepository.findByExternalIdIn(Set.of(2L))).thenReturn(List.of(team));
        when(playerRepository.findByExternalIdIn(Set.of(1L))).thenReturn(List.of(player));

        service.process(List.of(statistics()));

        assertThat(league.getName()).isEqualTo("League");
        assertThat(league.getCountry()).isEqualTo("Country");
        assertThat(team.getName()).isEqualTo("Team");
        assertThat(player.getName()).isEqualTo("Player");
        assertThat(player.getGoals()).isEqualTo(4);
        verify(leagueRepository).saveAll(List.of());
        verify(teamRepository).saveAll(List.of());
        verify(playerRepository).saveAll(List.of());
    }

    @Test
    void rejectsNullStatistics() {
        assertThrows(NullPointerException.class, () -> service.process(null));
    }

    private PlayerStatistics statistics() {
        return new PlayerStatistics(
            1L, "Player", 2L, "Team", 3L, "League", "Country",
            24, 180, 75, "Forward", 10, 900, 4, 2,
            1.6f, 0.6f, 1.59f, 80.99f, 2.39f, 3
        );
    }
}
