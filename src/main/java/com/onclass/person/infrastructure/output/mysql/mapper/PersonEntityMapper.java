package com.onclass.person.infrastructure.output.mysql.mapper;

import com.onclass.person.domain.model.Person;
import com.onclass.person.infrastructure.output.mysql.entity.PersonEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// Convierte entre el modelo de dominio y la entidad de infraestructura.
@Mapper(componentModel = "spring")
public interface PersonEntityMapper {

    @Mapping(target = "normalizedEmail", expression = "java(normalizeEmail(person.getEmail()))")
    @Mapping(target = "enrolledBootcampIds", expression = "java(serializeBootcampIds(person.getEnrolledBootcampIds()))")
    PersonEntity toEntity(Person person);

    default Person toDomain(PersonEntity entity) {
        return Person.rehydrate(entity.getId(), entity.getEmail(), deserializeBootcampIds(entity.getEnrolledBootcampIds()));
    }

    // Normaliza email para bÃºsquedas case-insensitive.
    default String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    // Convierte lista de ids a csv para persistencia.
    default String serializeBootcampIds(List<Long> bootcampIds) {
        return bootcampIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    // Convierte csv persistido a lista de ids.
    default List<Long> deserializeBootcampIds(String csvIds) {
        if (csvIds == null || csvIds.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csvIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::parseLong)
                .toList();
    }
}
