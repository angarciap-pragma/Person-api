package com.onclass.person.infrastructure.output.webclient;

import com.onclass.person.domain.model.ReportParticipant;
import com.onclass.person.domain.port.ReportCommandPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReportCommandAdapter implements ReportCommandPort {

    private final WebClient.Builder webClientBuilder;

    @Value("${report.api.base-url:http://localhost:8084}")
    private String reportApiBaseUrl;

    @Override
    public Mono<Void> syncBootcampParticipants(Long bootcampId, List<ReportParticipant> participants) {
        WebClient webClient = webClientBuilder.baseUrl(reportApiBaseUrl).build();

        SyncParticipantsRequest request = new SyncParticipantsRequest(
                participants == null
                        ? List.of()
                        : participants.stream()
                        .map(participant -> new SyncParticipantsRequest.ParticipantRequest(
                                participant.id(),
                                participant.name(),
                                participant.email()
                        ))
                        .toList()
        );

        log.debug("Syncing report participants for bootcampId={} at report-api='{}'", bootcampId, reportApiBaseUrl);

        return webClient.put()
                .uri("/api/v1/reports/bootcamps/{bootcampId}/participants", bootcampId)
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .doOnNext(response -> log.info(
                        "Report participants synchronized for bootcampId={} status={}",
                        bootcampId,
                        response.getStatusCode()
                ))
                .then();
    }

    private record SyncParticipantsRequest(List<ParticipantRequest> participants) {
        private record ParticipantRequest(Long id, String name, String email) {
        }
    }
}
