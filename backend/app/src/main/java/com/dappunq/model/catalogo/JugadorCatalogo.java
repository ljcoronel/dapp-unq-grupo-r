package com.dappunq.model.catalogo;

public record JugadorCatalogo(
        Long id,
        Long externalId,
        String name,
        Long teamExternalId,
        String teamName,
        String leagueCode,
        String leagueName,
        String leagueCountry,
        Integer age,
        Integer heightCM,
        Integer weightKG,
        String position,
        Integer appearances,
        Integer minutesPlayed,
        Integer goals,
        Integer assists,
        Integer yellowCards,
        Integer redCards,
        Float avgShotsPerGame,
        Float passSuccessPercentage,
        Float aerialsWon,
        Integer timesManOfTheMatch
) {
}
