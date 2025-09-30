package com.example.leonparse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventDto {
    private String id;
    private String name;
    private Long kickoff;
    private LeagueDto league;
    private List<MarketDto> markets;
}
