package com.onclass.person.domain.port;

import com.onclass.person.domain.model.ReportParticipant;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ReportCommandPort {

    // Sincroniza en report-api los participantes actuales de un bootcamp.
    Mono<Void> syncBootcampParticipants(Long bootcampId, List<ReportParticipant> participants);
}
