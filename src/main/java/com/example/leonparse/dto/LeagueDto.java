package com.example.leonparse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeagueDto {
    private String id;
    private String name;
    private Boolean top;
    private SportPreviewDto sport;
}
