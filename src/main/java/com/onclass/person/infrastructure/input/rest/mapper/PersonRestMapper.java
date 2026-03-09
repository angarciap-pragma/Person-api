package com.onclass.person.infrastructure.input.rest.mapper;

import com.onclass.person.domain.model.Person;
import com.onclass.person.infrastructure.input.rest.dto.response.EnrollmentResponse;
import org.mapstruct.Mapper;

// Convierte entre DTOs HTTP y el modelo de dominio.
@Mapper(componentModel = "spring")
public interface PersonRestMapper {

    EnrollmentResponse toResponse(Person person);
}
