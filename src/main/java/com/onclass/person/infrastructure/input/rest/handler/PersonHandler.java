package com.onclass.person.infrastructure.input.rest.handler;

import com.onclass.person.domain.usecase.EnrollPersonUseCase;
import com.onclass.person.domain.exception.ValidationException;
import com.onclass.person.infrastructure.input.rest.dto.request.EnrollPersonRequest;
import com.onclass.person.infrastructure.input.rest.mapper.PersonRestMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class PersonHandler {

    private final EnrollPersonUseCase enrollPersonUseCase;
    private final PersonRestMapper personRestMapper;
    private final Validator validator;

    // Inscribe una persona a un bootcamp validando reglas HU7.
    public Mono<ServerResponse> enrollPerson(ServerRequest request) {
        log.info("HTTP POST {} - starting person enrollment", request.path());
        return request.bodyToMono(EnrollPersonRequest.class)
                .switchIfEmpty(Mono.error(new ValidationException("Enrollment payload is required")))
                .flatMap(this::validateRequest)
                .doOnNext(validRequest -> log.info(
                        "Processing enrollment for email='{}' bootcampId={}",
                        validRequest.email(), validRequest.bootcampId()))
                .flatMap(validRequest -> enrollPersonUseCase.enroll(validRequest.email(), validRequest.bootcampId()))
                .map(personRestMapper::toResponse)
                .doOnNext(response -> log.info("Enrollment completed for personId={}", response.id()))
                .doOnError(error -> log.error("Error enrolling person: {}", error.getMessage()))
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    // Ejecuta validaciones de bean validation sobre el request.
    private Mono<EnrollPersonRequest> validateRequest(EnrollPersonRequest request) {
        Set<ConstraintViolation<EnrollPersonRequest>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return Mono.just(request);
        }
        String message = violations.iterator().next().getMessage();
        return Mono.error(new ValidationException(message));
    }
}
