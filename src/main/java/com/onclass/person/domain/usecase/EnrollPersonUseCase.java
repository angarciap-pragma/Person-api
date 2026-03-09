package com.onclass.person.domain.usecase;

import com.onclass.person.domain.model.Person;
import reactor.core.publisher.Mono;

public interface EnrollPersonUseCase {

    Mono<Person> enroll(String email, Long bootcampId);
}
