package com.dappunq.model.statistics;

public record PlayerStatistics(
    Long externalId,
    String name,
    Long teamExternalId,
    String teamName,
    Long leagueExternalId,
    String leagueName,
    String leagueCountry,
    Integer age,
    Integer heightCm,
    Integer weightKg,
    String position,
    Integer appearances,
    Integer minutesPlayed,
    Integer goals,
    Integer assists,
    Float yellowCards,
    Float redCards,
    Float shotsPerGame,
    Float passSuccessPercentage,
    Float aerialsWonPerGame,
    Integer timesManOfTheMatch
) {
}
