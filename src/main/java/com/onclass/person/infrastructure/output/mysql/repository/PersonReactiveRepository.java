package com.onclass.person.infrastructure.output.mysql.repository;

import com.onclass.person.infrastructure.output.mysql.entity.PersonEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PersonReactiveRepository extends ReactiveCrudRepository<PersonEntity, Long> {

    Mono<PersonEntity> findByNormalizedEmail(String normalizedEmail);
}
