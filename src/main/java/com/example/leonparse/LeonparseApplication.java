package com.example.leonparse;

import com.example.leonparse.dto.EventDto;
import com.example.leonparse.dto.MarketDto;
import com.example.leonparse.dto.RunnerDto;
import com.example.leonparse.service.LeonService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Set;

@SpringBootApplication
@EnableFeignClients
@RequiredArgsConstructor
public class LeonparseApplication implements ApplicationRunner {

    private final LeonService leonService;

    public static void main(String[] args) {
        SpringApplication.run(LeonparseApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) {
        leonService.getFirstTwoEventOfTopLeaguesAsync(Set.of("Football", "Ice Hockey", "Tennis", "Basketball"))
                .thenAccept(events -> {
                    events.forEach(this::printEvent);
                });
    }

    private void printEvent(EventDto event) {
        StringBuilder sb = new StringBuilder();

        // League
        sb.append(event.getLeague().getSport().getName()).append(", ").append(event.getLeague().getName()).append("\n");

        // Match
        sb.append("\t");
        sb.append(event.getName()).append(", ").append(getKickOffAsUTC(event.getKickoff())).append(", ")
                .append(event.getId()).append("\n");

        for (MarketDto market : event.getMarkets()) {
            // Market
            sb.append("\t\t");
            sb.append(market.getName()).append("\n");

            // Runners
            for (RunnerDto runnerDto : market.getRunners()) {
                sb.append("\t\t\t");
                sb.append(runnerDto.getName()).append(", ").append(runnerDto.getPrice()).append(", ")
                        .append(runnerDto.getId()).append("\n");
            }
        }

        System.out.println(sb);
    }

    private String getKickOffAsUTC(Long kickoff) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(kickoff), ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'"));
    }
}
