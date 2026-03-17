package com.onclass.person.infrastructure.input.rest.router;

import com.onclass.person.infrastructure.input.rest.dto.request.EnrollPersonRequest;
import com.onclass.person.infrastructure.input.rest.dto.response.EnrollmentResponse;
import com.onclass.person.infrastructure.input.rest.dto.response.ErrorResponse;
import com.onclass.person.infrastructure.input.rest.handler.PersonHandler;
import com.onclass.person.infrastructure.input.rest.routes.PersonRoutes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

// Configura rutas funcionales WebFlux del modulo de personas.
/**
 * Configura las rutas funcionales y la documentacion OpenAPI del microservicio de personas.
 */
@Configuration
public class PersonRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = PersonRoutes.ENROLLMENT_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "enrollPerson",
                            summary = "Enroll person in bootcamp",
                            description = "Enrolls a person in a bootcamp validating overlap and max simultaneous enrollments",
                            requestBody = @RequestBody(
                                    required = true,
                                    description = "Payload to enroll a person",
                                    content = @Content(schema = @Schema(implementation = EnrollPersonRequest.class))
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Enrollment completed",
                                            content = @Content(schema = @Schema(implementation = EnrollmentResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid payload",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "Bootcamp not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "Enrollment conflict",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> personRoutes(PersonHandler personHandler) {
        return RouterFunctions
                .route(POST(PersonRoutes.ENROLLMENT_PATH),
                        personHandler::enrollPerson);
    }
}
