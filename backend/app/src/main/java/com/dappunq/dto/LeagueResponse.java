package com.dappunq.dto;

import com.dappunq.persistence.entities.LeagueEntity;

public record LeagueResponse(
        String codigo,
        String nombre,
        String pais
) {
    public static LeagueResponse from(LeagueEntity league) {
        return new LeagueResponse(String.valueOf(league.getExternalId()), league.getName(), league.getCountry());
    }
}
