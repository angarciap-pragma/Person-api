package com.onclass.person.domain.model;

import com.onclass.person.domain.exception.ValidationException;
import lombok.Getter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Representa la entidad de dominio persona y sus reglas de inscripcion.
 */
@Getter
public class Person {

    private final Long id;
    private final String email;
    private final String normalizedEmail;
    private final List<Long> enrolledBootcampIds;

    private Person(Long id, String email, List<Long> enrolledBootcampIds) {
        this.id = id;
        this.email = validateEmail(email);
        this.normalizedEmail = this.email.toLowerCase(Locale.ROOT);
        this.enrolledBootcampIds = validateEnrolledBootcampIds(enrolledBootcampIds);
    }

    // Factory para crear una nueva persona sin inscripciones iniciales.
    public static Person createNew(String email) {
        return new Person(null, email, List.of());
    }

    // Factory para reconstruir la persona desde base de datos.
    public static Person rehydrate(Long id, String email, List<Long> enrolledBootcampIds) {
        if (id == null) {
            throw new ValidationException("Person id is required");
        }
        return new Person(id, email, enrolledBootcampIds);
    }

    // Retorna una copia del agregado con el bootcamp agregado al historial de inscripcion.
    public Person enroll(Long bootcampId) {
        Long validBootcampId = validateBootcampId(bootcampId);
        if (enrolledBootcampIds.contains(validBootcampId)) {
            throw new ValidationException("Person is already enrolled in this bootcamp");
        }

        List<Long> updatedBootcampIds = new ArrayList<>(enrolledBootcampIds);
        updatedBootcampIds.add(validBootcampId);
        return new Person(id, email, updatedBootcampIds);
    }

    private static String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Person email is required");
        }
        return email.trim();
    }

    private static List<Long> validateEnrolledBootcampIds(List<Long> enrolledBootcampIds) {
        if (enrolledBootcampIds == null) {
            return List.of();
        }

        List<Long> values = new ArrayList<>(enrolledBootcampIds);
        if (values.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ValidationException("Person enrolledBootcampIds contain invalid ids");
        }

        Set<Long> unique = new LinkedHashSet<>(values);
        if (unique.size() != values.size()) {
            throw new ValidationException("Person enrolledBootcampIds cannot be repeated");
        }

        return List.copyOf(values);
    }

    private static Long validateBootcampId(Long bootcampId) {
        if (bootcampId == null || bootcampId <= 0) {
            throw new ValidationException("Bootcamp id must be greater than 0");
        }
        return bootcampId;
    }
}
