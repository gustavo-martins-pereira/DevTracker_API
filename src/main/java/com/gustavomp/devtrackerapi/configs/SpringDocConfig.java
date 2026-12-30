package com.gustavomp.devtrackerapi.configs;

import com.gustavomp.devtrackerapi.exceptions.GlobalExceptionHandler;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MapSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class SpringDocConfig {

    private static final String ERROR_SCHEMA = "ErrorResponse";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT"))
                        .addSchemas(ERROR_SCHEMA, errorSchema())
                        .addResponses("BadRequest", errorResponse("Invalid request data", 400,
                                Map.of("name", "The 'name' must be greater than 2 characters")))
                        .addResponses("InvalidCredentials", errorResponse("Invalid username or password", 401,
                                "Invalid credentials"))
                        .addResponses("Unauthorized", new ApiResponse()
                                .description("Missing, invalid or expired token"))
                        .addResponses("NotFound", errorResponse("Resource not found", 404,
                                "Entity with id 1 not found"))
                        .addResponses("Conflict", errorResponse("A record with this data already exists", 409,
                                "Username already taken"))
                        .addResponses("InternalServerError", errorResponse("Unexpected server error", 500,
                                "Unexpected error"))
                        .addResponses("BadGateway", errorResponse("Failed to retrieve the exchange rate from AwesomeAPI", 502,
                                "Unable to retrieve the USD/BRL exchange rate")))
                .info(new Info()
                        .title("DevTracker API")
                        .version("1.1.0")
                        .description("REST API for managing clients, development projects "
                                + "(fixed price or hourly rate) and their financial transactions, "
                                + "with amounts in BRL or converted to USD.")
                        .contact(new Contact()
                                .name("Gustavo Martins Pereira")
                                .url("https://github.com/gustavo-martins-pereira"))
                        .license(new License()
                                .name("The Unlicense")
                                .url("https://unlicense.org")));
    }

    /**
     * Adds the responses shared by many endpoints, so controllers only declare their own.
     * <ul>
     *     <li>{@code 401}: only operations that require authentication</li>
     *     <li>{@code 500}: every operation</li>
     * </ul>
     *
     * @return the customizer springdoc applies to the generated specification
     */
    @Bean
    public OpenApiCustomizer commonResponsesCustomizer() {
        return openApi -> openApi.getPaths().values().stream()
                .flatMap(path -> path.readOperations().stream())
                .forEach(operation -> {
                    if (operation.getSecurity() != null && !operation.getSecurity().isEmpty()) {
                        operation.getResponses().addApiResponse("401", new ApiResponse().$ref("Unauthorized"));
                    }
                    operation.getResponses().addApiResponse("500", new ApiResponse().$ref("InternalServerError"));
                });
    }

    /**
     * Builds the schema of the error body returned by {@link GlobalExceptionHandler}.
     * <p>
     * Keep both in sync: this schema is written by hand and does not follow changes made to the handler.
     *
     * @return the schema with the {@code timestamp}, {@code status} and {@code error} fields
     */
    private static Schema<?> errorSchema() {
        return new ObjectSchema()
                .addProperty("timestamp", new StringSchema().format("date-time"))
                .addProperty("status", new IntegerSchema())
                .addProperty("error", new Schema<>()
                        .description("Error message or a map of errors by field")
                        .addOneOfItem(new StringSchema())
                        .addOneOfItem(new MapSchema().additionalProperties(new StringSchema())));
    }

    /**
     * Builds a reusable JSON error response, with an example body that follows {@link #errorSchema()}.
     *
     * @param description text shown for the response in Swagger UI
     * @param status      HTTP status code shown in the example
     * @param error       example error: a message, or a map of messages by field
     * @return the response to be registered in the OpenAPI components
     */
    private static ApiResponse errorResponse(String description, int status, Object error) {
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("timestamp", "2026-01-01T12:00:00");
        example.put("status", status);
        example.put("error", error);

        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(
                        org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                        new MediaType()
                                .schema(new Schema<>().$ref(ERROR_SCHEMA))
                                .example(example)));
    }

}
