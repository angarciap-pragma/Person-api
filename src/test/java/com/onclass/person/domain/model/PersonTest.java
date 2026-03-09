package com.onclass.person.domain.model;

import com.onclass.person.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PersonTest {

    @Test
    void shouldCreateNewPersonWithoutEnrollments() {
        Person person = Person.createNew("Student@Email.com");

        assertEquals("Student@Email.com", person.getEmail());
        assertEquals("student@email.com", person.getNormalizedEmail());
        assertEquals(List.of(), person.getEnrolledBootcampIds());
    }

    @Test
    void shouldAddEnrollmentWhenEnrollIsCalled() {
        Person person = Person.createNew("student@email.com");

        Person updated = person.enroll(7L);

        assertEquals(List.of(7L), updated.getEnrolledBootcampIds());
    }

    @Test
    void shouldFailWhenEnrollsTwiceInSameBootcamp() {
        Person person = Person.rehydrate(1L, "student@email.com", List.of(7L));

        ValidationException exception = assertThrows(ValidationException.class, () -> person.enroll(7L));

        assertEquals("Person is already enrolled in this bootcamp", exception.getMessage());
    }
}
