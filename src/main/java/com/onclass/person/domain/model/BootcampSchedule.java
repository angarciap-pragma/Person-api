package com.onclass.person.domain.model;

import java.time.LocalDate;

// Representa los datos mÃ­nimos de agenda del bootcamp para validar solapes.
public record BootcampSchedule(Long id, LocalDate launchDate, Integer durationWeeks) {
}
