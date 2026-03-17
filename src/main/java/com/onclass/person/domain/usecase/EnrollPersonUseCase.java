package com.onclass.person.domain.usecase;

import com.onclass.person.domain.model.Person;
import reactor.core.publisher.Mono;

/**
 * Declara el caso de uso para inscribir personas en bootcamps.
 */
public interface EnrollPersonUseCase {

    Mono<Person> enroll(String email, Long bootcampId);
}
