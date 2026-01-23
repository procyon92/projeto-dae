package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security;

import io.jsonwebtoken.Jwts;
import jakarta.annotation.Priority;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;

import javax.crypto.SecretKey;
import java.security.Principal;
import java.util.logging.Logger;

@Provider
@Authenticated
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {

    private static final Logger logger = Logger.getLogger(AuthenticationFilter.class.getName());

    @Inject
    private UserBean userBean;

    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext requestContext) {

        // --- 0. REGRA DE EXCEÇÃO (PermitAll) ---
        if (resourceInfo.getResourceMethod().isAnnotationPresent(PermitAll.class) ||
            resourceInfo.getResourceClass().isAnnotationPresent(PermitAll.class)) {
            return;
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();

        try {
            SecretKey key = TokenIssuer.getSecretKey();

            var claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();
            String roleFromToken = claims.get("role", String.class); // Role que vem no JWT

            // --- NIVEL 2 DE SEGURANÇA (ZOMBIE TOKEN KILLER) ---
            if (!userBean.isUserActive(username)) {
                logger.warning("[SECURITY ALERT] Tentativa de acesso de conta suspensa: " + username);
                requestContext.abortWith(
                        Response.status(Response.Status.UNAUTHORIZED)
                                .entity("A sua conta encontra-se suspensa.")
                                .build());
                return;
            }

            final SecurityContext currentSecurityContext = requestContext.getSecurityContext();

            requestContext.setSecurityContext(new SecurityContext() {
                @Override
                public Principal getUserPrincipal() {
                    return () -> username;
                }

                @Override
                public boolean isUserInRole(String roleToCheck) {
                    // Reforço: Verificação nula e trim rigoroso
                    if (roleFromToken == null) return false;
                    
                    boolean hasRole = roleFromToken.equalsIgnoreCase(roleToCheck.trim());
                    
                    // DEBUG SÉNIOR: Descomenta a linha abaixo para ver no terminal exatamente o que o JAX-RS está a validar
                    // logger.info("Checking role: " + roleFromToken + " against " + roleToCheck + " -> Result: " + hasRole);
                    
                    return hasRole;
                }

                @Override
                public boolean isSecure() {
                    return currentSecurityContext.isSecure();
                }

                @Override
                public String getAuthenticationScheme() {
                    return "Bearer";
                }
            });

        } catch (Exception e) {
            logger.severe("Falha crítica no filtro de autenticação: " + e.getMessage());
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }
}