package com.example.leonparse.client;

import com.example.leonparse.config.LeonFeignClientConfig;
import com.example.leonparse.dto.EventDto;
import com.example.leonparse.dto.EventsResponseDto;
import com.example.leonparse.dto.SportDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "leonClient",
        configuration = LeonFeignClientConfig.class,
        url = "${leon.feign.client.base-url}"
)
public interface LeonClient {

    @GetMapping("${leon.feign.client.sports-path}")
    List<SportDto> getSports();

    @GetMapping("${leon.feign.client.events-path}")
    EventsResponseDto getEvents(@RequestParam("league_id") String leagueID);

    @GetMapping("${leon.feign.client.event-path}")
    EventDto getEvent(@RequestParam("eventId") String eventId);
}
