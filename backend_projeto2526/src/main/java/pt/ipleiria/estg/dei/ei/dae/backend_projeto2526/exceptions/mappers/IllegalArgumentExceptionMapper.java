package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.mappers;

import jakarta.json.Json;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider // Diz ao JAX-RS para registar este mapper
public class IllegalArgumentExceptionMapper implements ExceptionMapper<IllegalArgumentException> {

    @Override
    public Response toResponse(IllegalArgumentException exception) {
        // Envia uma resposta 400 Bad Request
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Json.createObjectBuilder()
                        // Inclui a mensagem da exceção, que é segura para o cliente ver
                        .add("error", exception.getMessage())
                        .build())
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
