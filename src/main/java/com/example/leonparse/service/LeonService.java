package com.example.leonparse.service;

import com.example.leonparse.client.LeonClient;
import com.example.leonparse.dto.EventDto;
import com.example.leonparse.dto.EventsResponseDto;
import com.example.leonparse.dto.LeaguePreviewDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class LeonService {

    private final LeonClient leonClient;
    private final ExecutorService executorService;

    public LeonService(LeonClient leonClient, @Value("${leon.max-concurrent-calls}") int maxConcurrentCalls) {
        this.leonClient = leonClient;
        this.executorService = Executors.newFixedThreadPool(maxConcurrentCalls);
    }

    public CompletableFuture<List<EventDto>> getFirstTwoEventOfTopLeaguesAsync(Set<String> sportNames) {
        return callAsync(() -> getTopLeaguesIds(sportNames))
                .exceptionally(ex -> {
                    System.err.println("Failed to get top leagues: " + ex.getMessage());
                    return Set.of();
                })
                .thenCompose(leagueIds -> {
                    List<CompletableFuture<List<EventDto>>> futures = leagueIds.stream()
                            .map(this::getFirstTwoEventsForLeagueAsync)
                            .collect(Collectors.toList());
                    return allOf(futures)
                            .thenApply(listOfLists -> listOfLists.stream()
                                    .flatMap(List::stream)
                                    .collect(Collectors.toList()));
                });
    }

    private CompletableFuture<List<EventDto>> getFirstTwoEventsForLeagueAsync(String leagueId) {
        return callAsync(() -> leonClient.getEvents(leagueId))
                .exceptionally(ex -> {
                    System.err.println("Failed to get events for league " + leagueId + ": " + ex.getMessage());
                    return new EventsResponseDto(List.of());
                })
                .thenCompose(eventsResponse -> {
                    List<CompletableFuture<EventDto>> eventFutures = eventsResponse.getEvents().stream()
                            .limit(2)
                            .map(eventPreview -> callAsync(() -> leonClient.getEvent(eventPreview.getId())))
                            .collect(Collectors.toList());
                    return allOf(eventFutures);
                })
                .exceptionally(ex -> {
                    System.err.println("Error processing league " + leagueId + ": " + ex.getMessage());
                    return List.of();
                });
    }

    private Set<String> getTopLeaguesIds(Set<String> sportNames) {
        return leonClient.getSports().stream()
                .filter(sport -> sportNames.contains(sport.getName()))
                .flatMap(sport -> sport.getRegions().stream())
                .flatMap(region -> region.getLeagues().stream())
                .filter(LeaguePreviewDto::getTop)
                .map(LeaguePreviewDto::getId)
                .collect(Collectors.toSet());
    }

    private <T> CompletableFuture<T> callAsync(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, executorService);
    }

    public <T> CompletableFuture<List<T>> allOf(List<CompletableFuture<T>> futures) {
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toList()));
    }
}
