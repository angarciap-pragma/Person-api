package com.onclass.person.application.service;

import com.onclass.person.domain.exception.ConflictException;
import com.onclass.person.domain.exception.NotFoundException;
import com.onclass.person.domain.exception.ValidationException;
import com.onclass.person.domain.model.BootcampSchedule;
import com.onclass.person.domain.model.Person;
import com.onclass.person.domain.model.ReportParticipant;
import com.onclass.person.domain.port.BootcampScheduleQueryPort;
import com.onclass.person.domain.port.PersonRepositoryPort;
import com.onclass.person.domain.port.ReportCommandPort;
import com.onclass.person.domain.usecase.EnrollPersonUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
/**
 * Implementa el caso de uso encargado de inscribir personas en bootcamps.
 */
public class EnrollPersonService implements EnrollPersonUseCase {

    private static final int MAX_SIMULTANEOUS_BOOTCAMPS = 5;

    private final PersonRepositoryPort personRepositoryPort;
    private final BootcampScheduleQueryPort bootcampScheduleQueryPort;
    private final ReportCommandPort reportCommandPort;

    @Override
    public Mono<Person> enroll(String email, Long bootcampId) {
        return Mono.defer(() -> {
            // Paso 1: validamos datos basicos del comando.
            String normalizedEmail = normalizeEmail(email);
            validateBootcampId(bootcampId);
            log.debug("Starting enrollPerson for email='{}' bootcampId={}", normalizedEmail, bootcampId);

            // Paso 2: confirmamos que el bootcamp existe y su agenda es valida.
            return bootcampScheduleQueryPort.findByIds(List.of(bootcampId))
                    .flatMap(targetSchedules -> {
                        if (targetSchedules.isEmpty()) {
                            return Mono.error(new NotFoundException("Bootcamp not found"));
                        }
                        BootcampSchedule targetSchedule = targetSchedules.get(0);
                        validateSchedule(targetSchedule);

                        // Paso 3: buscamos persona por email. Si no existe, se crea con primera inscripcion.
                        return personRepositoryPort.findByNormalizedEmail(normalizedEmail)
                                .switchIfEmpty(Mono.just(Person.createNew(normalizedEmail)))
                                .flatMap(existingPerson -> validateAndPersistEnrollment(existingPerson, bootcampId, targetSchedule));
                    });
        });
    }

    // Encapsula reglas HU7 para mantener el metodo principal legible.
    private Mono<Person> validateAndPersistEnrollment(Person existingPerson, Long bootcampId, BootcampSchedule targetSchedule) {
        // Regla HU7: una persona no puede inscribirse dos veces al mismo bootcamp.
        if (existingPerson.getEnrolledBootcampIds().contains(bootcampId)) {
            return Mono.error(new ConflictException("Person is already enrolled in this bootcamp"));
        }

        // Regla HU7: maximo 5 bootcamps simultaneos por persona.
        if (existingPerson.getEnrolledBootcampIds().size() >= MAX_SIMULTANEOUS_BOOTCAMPS) {
            return Mono.error(new ValidationException("Person can only enroll in up to 5 bootcamps"));
        }

        // Si es su primera inscripcion, no hay nada que comparar y persistimos directo.
        if (existingPerson.getEnrolledBootcampIds().isEmpty()) {
            Person updatedPerson = existingPerson.enroll(bootcampId);
            return persistAndPublish(updatedPerson, bootcampId);
        }

        // Regla HU7: no se permiten bootcamps con traslape de fechas.
        return bootcampScheduleQueryPort.findByIds(existingPerson.getEnrolledBootcampIds())
                .flatMap(existingSchedules -> {
                    existingSchedules.forEach(this::validateSchedule);
                    if (hasOverlap(existingSchedules, targetSchedule)) {
                        return Mono.error(new ConflictException("Bootcamp schedule overlaps with an existing enrollment"));
                    }

                    // Si pasa todas las reglas, persistimos el agregado con nueva inscripcion.
                    Person updatedPerson = existingPerson.enroll(bootcampId);
                    return persistAndPublish(updatedPerson, bootcampId);
                });
    }

    // Persiste enrollment y luego sincroniza participantes en report-api de forma asyncrona.
    private Mono<Person> persistAndPublish(Person updatedPerson, Long bootcampId) {
        return personRepositoryPort.save(updatedPerson)
                .doOnSuccess(saved -> {
                    log.info(
                            "Enrollment completed for email='{}' in bootcampId={}",
                            saved.getNormalizedEmail(),
                            bootcampId
                    );
                    syncReportParticipantsAsync(bootcampId);
                });
    }

    // Recalcula participantes del bootcamp y los envia a report-api sin bloquear HU7.
    private void syncReportParticipantsAsync(Long bootcampId) {
        personRepositoryPort.findAll()
                .filter(person -> person.getEnrolledBootcampIds().contains(bootcampId))
                .map(person -> new ReportParticipant(
                        person.getId(),
                        deriveNameFromEmail(person.getEmail()),
                        person.getEmail()
                ))
                .collectList()
                .flatMap(participants -> reportCommandPort.syncBootcampParticipants(bootcampId, participants))
                .doOnSuccess(unused -> log.info("HU9 sync completed for bootcampId={}", bootcampId))
                .doOnError(error -> log.warn("HU9 sync failed for bootcampId={}: {}", bootcampId, error.getMessage()))
                .onErrorResume(error -> Mono.empty())
                .subscribe();
    }

    // Deriva un nombre basico desde el email para poder poblar HU9 mientras no exista perfil de persona.
    private String deriveNameFromEmail(String email) {
        if (email == null || email.isBlank()) {
            return "Unknown";
        }

        String localPart = email.split("@")[0].replace(".", " ").replace("_", " ").replace("-", " ").trim();
        if (localPart.isBlank()) {
            return "Unknown";
        }

        String[] words = localPart.split("\\s+");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.isBlank()) {
                continue;
            }
            builder.append(word.substring(0, 1).toUpperCase(Locale.ROOT))
                    .append(word.substring(1).toLowerCase(Locale.ROOT));
            if (i < words.length - 1) {
                builder.append(" ");
            }
        }
        return builder.toString().trim();
    }

    // Normaliza email para busquedas case-insensitive.
    private String normalizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Person email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Valida identificador de bootcamp de entrada.
    private void validateBootcampId(Long bootcampId) {
        if (bootcampId == null || bootcampId <= 0) {
            throw new ValidationException("Bootcamp id must be greater than 0");
        }
    }

    // Valida que la agenda remota tenga datos suficientes para comparar fechas.
    private void validateSchedule(BootcampSchedule schedule) {
        if (schedule == null || schedule.id() == null || schedule.id() <= 0) {
            throw new ValidationException("Bootcamp schedule id is invalid");
        }
        if (schedule.launchDate() == null) {
            throw new ValidationException("Bootcamp launchDate is required");
        }
        if (schedule.durationWeeks() == null || schedule.durationWeeks() <= 0) {
            throw new ValidationException("Bootcamp durationWeeks must be greater than 0");
        }
    }

    // Detecta interseccion temporal entre bootcamp objetivo y bootcamps existentes.
    private boolean hasOverlap(List<BootcampSchedule> existingSchedules, BootcampSchedule targetSchedule) {
        Map<Long, BootcampSchedule> existingById = existingSchedules.stream()
                .collect(Collectors.toMap(BootcampSchedule::id, Function.identity(), (left, right) -> left));

        return existingById.values().stream()
                .anyMatch(existing -> overlaps(existing, targetSchedule));
    }

    // Regla de solape: [startA, endA) intersecta [startB, endB) si startA < endB y startB < endA.
    private boolean overlaps(BootcampSchedule left, BootcampSchedule right) {
        LocalDate leftStart = left.launchDate();
        LocalDate leftEndExclusive = leftStart.plusWeeks(left.durationWeeks());
        LocalDate rightStart = right.launchDate();
        LocalDate rightEndExclusive = rightStart.plusWeeks(right.durationWeeks());

        return leftStart.isBefore(rightEndExclusive) && rightStart.isBefore(leftEndExclusive);
    }
}
