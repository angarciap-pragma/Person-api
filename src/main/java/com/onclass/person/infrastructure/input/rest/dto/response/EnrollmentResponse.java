package com.onclass.person.infrastructure.input.rest.dto.response;

import java.util.List;

public record EnrollmentResponse(Long id, String email, List<Long> enrolledBootcampIds) {

}
