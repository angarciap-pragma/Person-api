package com.onclass.person.domain.port;

import com.onclass.person.domain.model.BootcampSchedule;
import reactor.core.publisher.Mono;

import java.util.List;

public interface BootcampScheduleQueryPort {

    // Consulta agendas de bootcamp por ids para validar solapes.
    Mono<List<BootcampSchedule>> findByIds(List<Long> bootcampIds);
}
