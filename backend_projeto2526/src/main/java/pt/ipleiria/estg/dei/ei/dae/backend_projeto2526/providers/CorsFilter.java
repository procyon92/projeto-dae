package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.providers;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

@Provider
public class CorsFilter implements ContainerResponseFilter {
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");
        responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");

        // Em vez de "*", listamos os métodos permitidos (exigência de segurança CORS)
        responseContext.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD, PATCH");

        // AQUI ESTÁ O ERRO: Tens de incluir o "Authorization" explicitamente
        responseContext.getHeaders().add("Access-Control-Allow-Headers", "Origin, Content-Type, Accept, Authorization, X-Requested-With");

        if (requestContext.getMethod().equals("OPTIONS")) {
            responseContext.setStatus(Response.Status.ACCEPTED.getStatusCode());
        }
    }
}
