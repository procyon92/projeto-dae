package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.mappers;

// Import your custom exception
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyConstraintViolationException;

import jakarta.json.Json;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider // Registers this class with JAX-RS
public class MyConstraintViolationExceptionMapper implements ExceptionMapper<MyConstraintViolationException> {

    @Override
    public Response toResponse(MyConstraintViolationException exception) {

        // The message from this exception is considered client-safe,
        // as it explains what constraint was violated (e.g., "Email already in use").
        String errorMessage = exception.getMessage();

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Json.createObjectBuilder()
                        .add("error", errorMessage)
                        .build())
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
