package com.onclass.person.infrastructure.config;

import com.onclass.person.application.service.EnrollPersonService;
import com.onclass.person.domain.port.BootcampScheduleQueryPort;
import com.onclass.person.domain.port.PersonRepositoryPort;
import com.onclass.person.domain.port.ReportCommandPort;
import com.onclass.person.domain.usecase.EnrollPersonUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Declara beans necesarios para armar el caso de uso en tiempo de ejecucion.
@Configuration
public class UseCaseConfig {

    // Expone el caso de uso HU7 de inscripciÃ³n.
    @Bean
    public EnrollPersonUseCase enrollPersonUseCase(
            PersonRepositoryPort personRepositoryPort,
            BootcampScheduleQueryPort bootcampScheduleQueryPort,
            ReportCommandPort reportCommandPort
    ) {
        return new EnrollPersonService(personRepositoryPort, bootcampScheduleQueryPort, reportCommandPort);
    }
}
