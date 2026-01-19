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
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.EmailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PasswordDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ResetPasswordDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.TokenIssuer;

import java.util.logging.Logger;

@Path("auth") // Rota: /api/auth
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthService {

    @EJB
    private UserBean userBean;

    @Context
    private SecurityContext securityContext;
    
    private static final Logger logger = Logger.getLogger("AuthService");

    @POST
    @Path("login")
    public Response authenticate(@Valid AuthDTO authDTO) {
        var user = userBean.authenticate(authDTO.getUsername(), authDTO.getPassword());

        if (user != null) {
            String role = Hibernate.getClass(user).getSimpleName();
            String tokenString = TokenIssuer.issue(user.getUsername(), role);
            return Response.ok(new TokenWrapper(tokenString)).build();
        }

        return Response.status(Response.Status.UNAUTHORIZED).build();
    }

    // --- LOGICA DE RECUPERAÇÃO DE PASSWORD (NOVOS ENDPOINTS) ---

    // Passo 1: Pedir o email
    @POST
    @Path("forgot-password")
    public Response forgotPassword(@Valid EmailDTO dto) {
        try {
            userBean.sendPasswordResetToken(dto.getEmail());
        } catch (MyEntityNotFoundException e) {
            // SEGURANÇA: Não devemos dizer "Email não encontrado" para evitar 
            // que atacantes varram a nossa BD à procura de emails válidos.
            // Apenas logamos o erro internamente.
            logger.warning("Tentativa de reset de password para email inexistente: " + dto.getEmail());
        } catch (Exception e) {
             logger.severe("Erro ao enviar email de recuperação: " + e.getMessage());
             return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao processar o pedido.").build();
        }
        
        // Resposta genérica sempre
        return Response.ok().entity("Se o email existir, receberá instruções para recuperar a password.").build();
    }

    // Passo 2: Definir a nova password com o token
    @POST
    @Path("reset-password")
    public Response resetPassword(@Valid ResetPasswordDTO dto) {
        // 1. Validação de confirmação (Frontend valida, mas Backend DEVE validar também)
        if (!dto.getNewPassword().equals(dto.getConfirmationPassword())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("As passwords não coincidem.").build();
        }

        try {
            userBean.resetPassword(dto.getToken(), dto.getNewPassword());
            return Response.ok().entity("Password alterada com sucesso. Pode fazer login agora.").build();
            
        } catch (MyEntityNotFoundException e) {
            // Token não encontrado
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (IllegalArgumentException e) {
            // Token expirado
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // -----------------------------------------------------------

    // EP03: Alterar Password (Autenticado - Mantido igual)
    @PATCH 
    @Path("password") 
    @Authenticated
    public Response changePassword(@Valid PasswordDTO dto) throws MyEntityNotFoundException {
        var username = securityContext.getUserPrincipal().getName();

        if (!dto.getNewPassword().equals(dto.getConfirmationPassword())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("New password and confirmation do not match.")
                    .build();
        }

        try {
            userBean.updatePassword(username, dto.getCurrentPassword(), dto.getNewPassword());
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
        
        return Response.ok().entity("Password changed successfully.").build();
    }
    
    public static class TokenWrapper {
        public String token;
        public TokenWrapper(String token) { this.token = token; }
    }
}