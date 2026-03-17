package com.onclass.person.application.service;

import com.onclass.person.domain.exception.ConflictException;
import com.onclass.person.domain.exception.NotFoundException;
import com.onclass.person.domain.exception.ValidationException;
import com.onclass.person.domain.model.BootcampSchedule;
import com.onclass.person.domain.model.Person;
import com.onclass.person.domain.port.BootcampScheduleQueryPort;
import com.onclass.person.domain.port.PersonRepositoryPort;
import com.onclass.person.domain.port.ReportCommandPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class EnrollPersonServiceTest {

    @Mock
    private PersonRepositoryPort personRepositoryPort;

    @Mock
    private BootcampScheduleQueryPort bootcampScheduleQueryPort;

    @Mock
    private ReportCommandPort reportCommandPort;

    private EnrollPersonService service;

    @BeforeEach
    void setUp() {
        service = new EnrollPersonService(personRepositoryPort, bootcampScheduleQueryPort, reportCommandPort);
    }

    @Test
    void shouldEnrollNewPersonWhenBootcampExists() {
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(10L))))
                .thenReturn(Mono.just(List.of(schedule(10L, "2026-04-01", 8))));
        when(personRepositoryPort.findByNormalizedEmail("student@email.com"))
                .thenReturn(Mono.empty());
        when(personRepositoryPort.save(any(Person.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(personRepositoryPort.findAll())
                .thenReturn(Flux.just(Person.rehydrate(1L, "student@email.com", List.of(10L))));
        when(reportCommandPort.syncBootcampParticipants(eq(10L), anyList()))
                .thenReturn(Mono.empty());

        StepVerifier.create(service.enroll("student@email.com", 10L))
                .assertNext(person -> {
                    assertEquals(1, person.getEnrolledBootcampIds().size());
                    assertTrue(person.getEnrolledBootcampIds().contains(10L));
                })
                .verifyComplete();
    }

    @Test
    void shouldFailWhenBootcampDoesNotExist() {
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(99L))))
                .thenReturn(Mono.just(List.of()));

        StepVerifier.create(service.enroll("student@email.com", 99L))
                .expectError(NotFoundException.class)
                .verify();

        verify(personRepositoryPort, never()).save(any(Person.class));
    }

    @Test
    void shouldFailWhenPersonAlreadyEnrolledInBootcamp() {
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(10L))))
                .thenReturn(Mono.just(List.of(schedule(10L, "2026-04-01", 8))));
        when(personRepositoryPort.findByNormalizedEmail("student@email.com"))
                .thenReturn(Mono.just(Person.rehydrate(1L, "student@email.com", List.of(10L))));

        StepVerifier.create(service.enroll("student@email.com", 10L))
                .expectError(ConflictException.class)
                .verify();

        verify(personRepositoryPort, never()).save(any(Person.class));
    }

    @Test
    void shouldFailWhenPersonAlreadyHasFiveBootcamps() {
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(6L))))
                .thenReturn(Mono.just(List.of(schedule(6L, "2026-07-01", 4))));
        when(personRepositoryPort.findByNormalizedEmail("student@email.com"))
                .thenReturn(Mono.just(Person.rehydrate(1L, "student@email.com", List.of(1L, 2L, 3L, 4L, 5L))));

        StepVerifier.create(service.enroll("student@email.com", 6L))
                .expectError(ValidationException.class)
                .verify();

        verify(personRepositoryPort, never()).save(any(Person.class));
    }

    @Test
    void shouldEnrollWhenSchedulesDoNotOverlap() {
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(10L))))
                .thenReturn(Mono.just(List.of(schedule(10L, "2026-07-01", 4))));
        when(personRepositoryPort.findByNormalizedEmail("student@email.com"))
                .thenReturn(Mono.just(Person.rehydrate(1L, "student@email.com", List.of(20L))));
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(20L))))
                .thenReturn(Mono.just(List.of(schedule(20L, "2026-04-01", 6))));
        when(personRepositoryPort.save(any(Person.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(personRepositoryPort.findAll())
                .thenReturn(Flux.just(Person.rehydrate(1L, "student@email.com", List.of(20L, 10L))));
        when(reportCommandPort.syncBootcampParticipants(eq(10L), anyList()))
                .thenReturn(Mono.empty());

        StepVerifier.create(service.enroll("student@email.com", 10L))
                .assertNext(person -> {
                    assertEquals(2, person.getEnrolledBootcampIds().size());
                    assertTrue(person.getEnrolledBootcampIds().contains(10L));
                    assertTrue(person.getEnrolledBootcampIds().contains(20L));
                })
                .verifyComplete();
    }

    @Test
    void shouldFailWhenBootcampScheduleOverlaps() {
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(10L))))
                .thenReturn(Mono.just(List.of(schedule(10L, "2026-04-10", 8))));
        when(personRepositoryPort.findByNormalizedEmail("student@email.com"))
                .thenReturn(Mono.just(Person.rehydrate(1L, "student@email.com", List.of(20L))));
        when(bootcampScheduleQueryPort.findByIds(eq(List.of(20L))))
                .thenReturn(Mono.just(List.of(schedule(20L, "2026-04-01", 10))));

        StepVerifier.create(service.enroll("student@email.com", 10L))
                .expectError(ConflictException.class)
                .verify();

        verify(personRepositoryPort, never()).save(any(Person.class));
    }

    private BootcampSchedule schedule(Long id, String launchDate, Integer durationWeeks) {
        return new BootcampSchedule(id, LocalDate.parse(launchDate), durationWeeks);
    }
}
