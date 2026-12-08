package com.dappunq.service;

import com.dappunq.model.statistics.PlayerStatistics;
import com.dappunq.port.statistics.PlayerStatisticsProcessor;
import com.dappunq.persistence.LeagueEntity;
import com.dappunq.persistence.LeagueRepository;
import com.dappunq.persistence.PlayerEntity;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.TeamEntity;
import com.dappunq.persistence.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PlayerStatisticsProcessingService implements PlayerStatisticsProcessor {

    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;

    public PlayerStatisticsProcessingService(LeagueRepository leagueRepository,
                                             TeamRepository teamRepository,
                                             PlayerRepository playerRepository) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
    }

    @Transactional
    @Override
    public void process(List<PlayerStatistics> players) {
        Objects.requireNonNull(players, "players must not be null");

        Map<Long, LeagueEntity> leagues = new HashMap<>();
        Map<Long, TeamEntity> teams = new HashMap<>();
        List<PlayerEntity> playerEntities = new ArrayList<>();

        players.forEach(player -> {
            teams.computeIfAbsent(player.teamExternalId(), id -> new TeamEntity(id, player.teamName()));
            leagues.computeIfAbsent(player.leagueExternalId(),
                id -> new LeagueEntity(id, player.leagueName(), player.leagueCountry()));
            playerEntities.add(toPlayerEntity(player, teams.get(player.teamExternalId()), leagues.get(player.leagueExternalId())));
        });

        Map<Long, LeagueEntity> persistedLeagues = upsertLeagues(leagues);
        Map<Long, TeamEntity> persistedTeams = upsertTeams(teams);
        upsertPlayers(playerEntities, persistedTeams, persistedLeagues);
    }

    private PlayerEntity toPlayerEntity(PlayerStatistics player, TeamEntity team, LeagueEntity league) {
        return new PlayerEntity(
            player.externalId(),
            player.name(),
            team,
            league,
            player.age(),
            player.heightCm(),
            player.weightKg(),
            player.position(),
            player.appearances(),
            player.minutesPlayed(),
            player.goals(),
            player.assists(),
            Math.round(player.yellowCards()),
            Math.round(player.redCards()),
            truncateToOneDecimal(player.shotsPerGame()),
            truncateToOneDecimal(player.passSuccessPercentage()),
            truncateToOneDecimal(player.aerialsWonPerGame()),
            player.timesManOfTheMatch()
        );
    }

    private float truncateToOneDecimal(Float value) {
        return (float) (int) (value * 10) / 10f;
    }

    private Map<Long, LeagueEntity> upsertLeagues(Map<Long, LeagueEntity> scrapedLeagues) {
        Map<Long, LeagueEntity> persisted = scrapedLeagues.isEmpty()
            ? new HashMap<>()
            : leagueRepository.findByExternalIdIn(scrapedLeagues.keySet()).stream()
                .collect(Collectors.toMap(LeagueEntity::getExternalId, league -> league));

        List<LeagueEntity> newLeagues = new ArrayList<>();
        scrapedLeagues.forEach((externalId, scraped) -> {
            LeagueEntity existing = persisted.get(externalId);
            if (existing == null) {
                newLeagues.add(scraped);
                persisted.put(externalId, scraped);
            } else {
                existing.setName(scraped.getName());
                existing.setCountry(scraped.getCountry());
            }
        });
        leagueRepository.saveAll(newLeagues);
        return persisted;
    }

    private Map<Long, TeamEntity> upsertTeams(Map<Long, TeamEntity> scrapedTeams) {
        Map<Long, TeamEntity> persisted = scrapedTeams.isEmpty()
            ? new HashMap<>()
            : teamRepository.findByExternalIdIn(scrapedTeams.keySet()).stream()
                .collect(Collectors.toMap(TeamEntity::getExternalId, team -> team));

        List<TeamEntity> newTeams = new ArrayList<>();
        scrapedTeams.forEach((externalId, scraped) -> {
            TeamEntity existing = persisted.get(externalId);
            if (existing == null) {
                newTeams.add(scraped);
                persisted.put(externalId, scraped);
            } else {
                existing.setName(scraped.getName());
            }
        });
        teamRepository.saveAll(newTeams);
        return persisted;
    }

    private void upsertPlayers(List<PlayerEntity> scrapedPlayers,
                               Map<Long, TeamEntity> teams,
                               Map<Long, LeagueEntity> leagues) {
        scrapedPlayers.forEach(player -> {
            player.setTeam(teams.get(player.getTeam().getExternalId()));
            player.setLeague(leagues.get(player.getLeague().getExternalId()));
        });

        Map<Long, PlayerEntity> persisted = scrapedPlayers.isEmpty()
            ? new HashMap<>()
            : playerRepository.findByExternalIdIn(scrapedPlayers.stream()
                    .map(PlayerEntity::getExternalId)
                    .collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(PlayerEntity::getExternalId, player -> player));

        List<PlayerEntity> newPlayers = new ArrayList<>();
        scrapedPlayers.forEach(scraped -> {
            PlayerEntity existing = persisted.get(scraped.getExternalId());
            if (existing == null) {
                newPlayers.add(scraped);
            } else {
                existing.updateFrom(scraped);
            }
        });
        playerRepository.saveAll(newPlayers);
    }
}
