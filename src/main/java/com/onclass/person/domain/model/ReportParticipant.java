package com.onclass.person.domain.model;

// Representa el participante que se envia al snapshot de report-api.
public record ReportParticipant(Long id, String name, String email) {
}
