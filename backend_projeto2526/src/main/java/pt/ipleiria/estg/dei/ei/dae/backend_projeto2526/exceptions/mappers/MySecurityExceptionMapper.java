package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class MySecurityExceptionMapper implements ExceptionMapper<SecurityException> {
    @Override
    public Response toResponse(SecurityException e) {
        return Response.status(Response.Status.FORBIDDEN)
                .entity(e.getMessage())
                .build();
    }
}