package com.onclass.person.infrastructure.output.mysql.adapter;

import com.onclass.person.domain.model.Person;
import com.onclass.person.domain.port.PersonRepositoryPort;
import com.onclass.person.infrastructure.output.mysql.mapper.PersonEntityMapper;
import com.onclass.person.infrastructure.output.mysql.repository.PersonReactiveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Implementa el puerto de persistencia del dominio usando MySQL reactivo.
@Component
@Slf4j
@RequiredArgsConstructor
public class PersonRepositoryAdapter implements PersonRepositoryPort {

    private final PersonReactiveRepository personReactiveRepository;
    private final PersonEntityMapper personEntityMapper;

    // Busca una persona por email normalizado.
    @Override
    public Mono<Person> findByNormalizedEmail(String normalizedEmail) {
        log.debug("Finding person by normalizedEmail='{}'", normalizedEmail);
        return personReactiveRepository.findByNormalizedEmail(normalizedEmail)
                .map(personEntityMapper::toDomain);
    }

    // Persiste una persona en la base de datos.
    @Override
    public Mono<Person> save(Person person) {
        log.debug("Persisting person with email='{}'", person.getEmail());
        // Convierte el dominio a entidad para repositorio.
        return personReactiveRepository.save(personEntityMapper.toEntity(person))
                // Convierte la entidad guardada de vuelta al dominio.
                .map(personEntityMapper::toDomain)
                .doOnSuccess(saved -> log.info("Person persisted with id={}", saved.getId()));
    }

    @Override
    public Flux<Person> findAll() {
        return personReactiveRepository.findAll()
                .map(personEntityMapper::toDomain);
    }
}
