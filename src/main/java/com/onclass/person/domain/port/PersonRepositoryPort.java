package com.onclass.person.domain.port;

import com.onclass.person.domain.model.Person;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Define el contrato de persistencia reactiva para el agregado de personas.
 */
public interface PersonRepositoryPort {

    Mono<Person> save(Person person);

    // Busca una persona por email normalizado.
    Mono<Person> findByNormalizedEmail(String normalizedEmail);

    // Consulta todas las personas registradas.
    Flux<Person> findAll();

}
