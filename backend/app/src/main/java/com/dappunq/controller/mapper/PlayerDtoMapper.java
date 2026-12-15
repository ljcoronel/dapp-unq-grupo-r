package com.dappunq.controller.mapper;

import com.dappunq.dto.LeagueResponse;
import com.dappunq.dto.PlayerPageResponse;
import com.dappunq.dto.PlayerResponse;
import com.dappunq.dto.TeamResponse;
import com.dappunq.model.catalogo.PaginaCatalogo;
import org.springframework.stereotype.Component;

@Component
public class PlayerDtoMapper {
    public PlayerPageResponse toResponse(PaginaCatalogo pagina) {
        var items = pagina.items().stream()
                .map(jugador -> new PlayerResponse(
                        jugador.id(),
                        jugador.externalId(),
                        jugador.name(),
                        jugador.teamExternalId() == null ? null : new TeamResponse(jugador.teamExternalId(), jugador.teamName()),
                        jugador.leagueCode() == null ? null : new LeagueResponse(
                                jugador.leagueCode(), jugador.leagueName(), jugador.leagueCountry()),
                        jugador.age(),
                        jugador.heightCM(),
                        jugador.weightKG(),
                        jugador.position(),
                        jugador.appearances(),
                        jugador.minutesPlayed(),
                        jugador.goals(),
                        jugador.assists(),
                        jugador.yellowCards(),
                        jugador.redCards(),
                        jugador.avgShotsPerGame(),
                        jugador.passSuccessPercentage(),
                        jugador.aerialsWon(),
                        jugador.timesManOfTheMatch()
                ))
                .toList();
        return new PlayerPageResponse(items, pagina.pagina(), pagina.limite(),
                pagina.totalElements(), pagina.totalPages());
    }
}
