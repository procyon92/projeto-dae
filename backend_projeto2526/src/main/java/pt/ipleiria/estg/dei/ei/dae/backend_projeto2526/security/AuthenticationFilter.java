package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security;

import io.jsonwebtoken.Jwts;
import jakarta.annotation.Priority;
import jakarta.inject.Inject; // IMPORTANTE: Necessário para a Injeção
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;

import javax.crypto.SecretKey;
import java.security.Principal;

@Provider
@Authenticated
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {

    @Inject
    private UserBean userBean; // Injeção do EJB para acesso à BD

    @Override
    public void filter(ContainerRequestContext requestContext) {
        // 1. Obter o cabeçalho Authorization
        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);

        // 2. Validar se existe e começa por "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new NotAuthorizedException("Authorization header must be provided");
        }

        // 3. Extrair o token
        String token = authHeader.substring("Bearer ".length()).trim();

        try {
            // 4. Validar o token (Assinatura e Expiração)
            SecretKey key = TokenIssuer.getSecretKey();

            var claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();
            String role = claims.get("role", String.class);

            // --- NOVO: NIVEL 2 DE SEGURANÇA (ZOMBIE TOKEN KILLER) ---
            // Verifica na BD se o user ainda está ativo.
            // Se o admin o desativou há 1 segundo, esta linha impede o acesso
            // mesmo que o token ainda tenha 1 hora de vida.
            if (!userBean.isUserActive(username)) {
                System.err.println("[SECURITY ALERT] Tentativa de acesso de utilizador inativo: " + username);
                requestContext.abortWith(
                        Response.status(Response.Status.UNAUTHORIZED)
                                .entity("A sua conta foi desativada ou não existe.")
                                .build());
                return; // Interrompe imediatamente
            }
            // ---------------------------------------------------------

            // 5. Redefinir o SecurityContext
            final SecurityContext currentSecurityContext = requestContext.getSecurityContext();

            requestContext.setSecurityContext(new SecurityContext() {
                @Override
                public Principal getUserPrincipal() {
                    return () -> username;
                }

                @Override
                public boolean isUserInRole(String roleToCheck) {
                    return role.equals(roleToCheck.trim());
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
            // Log de erro útil para debug
            System.err.println("Autenticação falhou: " + e.getMessage());
            requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }
}