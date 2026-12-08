package com.dappunq.service;

import com.dappunq.dto.whoscored.PlayerStatDTO;
import com.dappunq.dto.whoscored.PlayerStatisticsResponse;
import com.dappunq.model.statistics.PlayerStatistics;
import com.dappunq.port.statistics.PlayerStatisticsSource;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WhoScoredScrapingService implements PlayerStatisticsSource {

    @Override
    public List<PlayerStatistics> scrape(int numberOfPlayers) {
        if (numberOfPlayers <= 0) {
            throw new IllegalArgumentException("numberOfPlayers must be a positive integer");
        }

        String url = "https://www.whoscored.com/statisticsfeed/1/getplayerstatistics?category=summary&subcategory=all&statsAccumulationType=" +
            "0&isCurrent=true&playerId=&teamIds=&matchId=&stageId=&tournamentOptions=2,3,4,5,22&sortBy=Rating&sortAscending=&age=" +
            "&ageComparisonType=&appearances=&appearancesComparisonType=&field=Overall&nationality=&positionOptions=&timeOfTheGameEnd=" +
            "&timeOfTheGameStart=&isMinApp=true&page=&includeZeroValues=&numberOfPlayersToPick=" + numberOfPlayers + "&incPens=";
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(true);
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
            .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36");

        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(options);
             BrowserContext context = browser.newContext(contextOptions);
             Page page = context.newPage()) {

            page.navigate(url);
            String json = page.textContent("body");

            PlayerStatisticsResponse response;
            try {
                response = new ObjectMapper().readValue(json, PlayerStatisticsResponse.class);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Could not parse WhoScored player statistics", e);
            }

            return response.playerTableStats().stream()
                .map(this::toPlayerStatistics)
                .toList();
        }
    }

    private PlayerStatistics toPlayerStatistics(PlayerStatDTO player) {
        return new PlayerStatistics(
            player.playerId(),
            player.name(),
            player.teamId(),
            player.teamName(),
            player.tournamentId(),
            player.tournamentName(),
            player.tournamentRegionName(),
            player.age(),
            player.height(),
            player.weight(),
            player.positionText(),
            player.apps(),
            player.minsPlayed(),
            player.goal(),
            player.assistTotal(),
            player.yellowCard(),
            player.redCard(),
            player.shotsPerGame(),
            player.passSuccess(),
            player.aerialWonPerGame(),
            player.manOfTheMatch()
        );
    }
}
