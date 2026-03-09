package com.onclass.person.infrastructure.output.webclient;

import com.onclass.person.domain.model.BootcampSchedule;
import com.onclass.person.domain.port.BootcampScheduleQueryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class BootcampScheduleQueryAdapter implements BootcampScheduleQueryPort {

    private final WebClient.Builder webClientBuilder;

    @Value("${bootcamp.api.base-url:http://localhost:8082}")
    private String bootcampApiBaseUrl;

    @Override
    public Mono<List<BootcampSchedule>> findByIds(List<Long> bootcampIds) {
        // Si no hay ids, devolvemos lista vacia para evitar llamadas remotas innecesarias.
        if (bootcampIds == null || bootcampIds.isEmpty()) {
            return Mono.just(List.of());
        }

        // Convertimos a set para filtrar rapido sin ids repetidos.
        Set<Long> requestedIds = bootcampIds.stream().collect(Collectors.toSet());
        WebClient webClient = webClientBuilder.baseUrl(bootcampApiBaseUrl).build();
        log.debug("Calling bootcamp-api at '{}' for ids={}", bootcampApiBaseUrl, bootcampIds);

        return webClient.get()
                .uri("/api/v1/bootcamps?page=0&size=1000&sortBy=name&direction=asc")
                .retrieve()
                .bodyToMono(BootcampPageResponse.class)
                .map(response -> response.content().stream()
                        .filter(item -> requestedIds.contains(item.id()))
                        .map(item -> new BootcampSchedule(item.id(), item.launchDate(), item.durationWeeks()))
                        .toList())
                .doOnNext(resolved -> log.debug("Resolved bootcamp schedules count={}", resolved.size()))
                // Propagamos error para que la capa HTTP responda 500 y no "not found" falso.
                .doOnError(error -> log.error("Unable to query bootcamp-api: {}", error.getMessage(), error));
    }

    private record BootcampPageResponse(List<BootcampResponseItem> content) {
    }

    private record BootcampResponseItem(Long id, LocalDate launchDate, Integer durationWeeks) {
    }
}
