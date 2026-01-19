package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.AuthDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PasswordDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.TokenIssuer;

@Path("auth") // Rota: /api/auth
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthService {

    @EJB
    private UserBean userBean;

    @Context
    private SecurityContext securityContext;

    @POST
    @Path("login")
    public Response authenticate(@Valid AuthDTO authDTO) {
        var user = userBean.authenticate(authDTO.getUsername(), authDTO.getPassword());

        if (user != null) {
            String role = Hibernate.getClass(user).getSimpleName();
            String tokenString = TokenIssuer.issue(user.getUsername(), role);
            
            // Melhoria: Retornar JSON em vez de string crua facilita o frontend
            return Response.ok(new TokenWrapper(tokenString)).build();
        }

        return Response.status(Response.Status.UNAUTHORIZED).build();
    }

    // EP03: Alterar Password (Mantemos aqui pois é gestão de credenciais)
    @PATCH 
    @Path("password") // Rota final: /api/auth/password
    @Authenticated
    public Response changePassword(@Valid PasswordDTO dto) throws MyEntityNotFoundException {
        // 1. Quem é o utilizador?
        var username = securityContext.getUserPrincipal().getName();

        // 2. Validação de confirmação
        if (!dto.getNewPassword().equals(dto.getConfirmationPassword())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("New password and confirmation do not match.")
                    .build();
        }

        // 3. Tenta atualizar
        try {
            userBean.updatePassword(username, dto.getCurrentPassword(), dto.getNewPassword());
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
        
        return Response.ok().entity("Password changed successfully.").build();
    }
    
    // Pequena classe auxiliar interna ou DTO externo para envolver o token
    public static class TokenWrapper {
        public String token;
        public TokenWrapper(String token) { this.token = token; }
    }
}