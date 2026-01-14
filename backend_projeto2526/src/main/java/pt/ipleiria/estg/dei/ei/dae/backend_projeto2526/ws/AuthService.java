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
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.TokenIssuer;

@Path("auth")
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
            String token = TokenIssuer.issue(user.getUsername(), role);
            return Response.ok(token).build();
        }

        return Response.status(Response.Status.UNAUTHORIZED).build();
    }

    @GET
    @Path("user")
    @Authenticated // Obriga a ter um Token válido
    public Response getAuthenticatedUser() throws MyEntityNotFoundException {
        // 1. Obter o username do Token (Seguro)
        var username = securityContext.getUserPrincipal().getName();

        // 2. Buscar dados à BD
        // Nota: O ExceptionMapper apanha o MyEntityNotFoundException se acontecer algo
        // estranho
        var user = userBean.findOrFail(username);

        return Response.ok(UserDTO.from(user)).build();
    }

    @PATCH // PATCH é semanticamente correto para "atualização parcial"
    @Path("user")
    @Authenticated
    public Response updateProfile(@Valid UserDTO dto) throws MyEntityNotFoundException {
        // 1. Quem é o utilizador? (Nunca confiar no DTO para identificar o user, usar o
        // Token!)
        var username = securityContext.getUserPrincipal().getName();

        // 2. Chamar o Bean específico que criámos (apenas muda nome e email)
        userBean.updateUser(username, dto.getName(), dto.getEmail());

        // 3. Devolver os dados atualizados (útil para o frontend atualizar a store)
        var updatedUser = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(updatedUser)).build();
    }

    @PATCH
    @Path("password")
    @Authenticated
    public Response changePassword(@Valid PasswordDTO dto) throws MyEntityNotFoundException {
        // 1. Quem é o utilizador?
        var username = securityContext.getUserPrincipal().getName();

        // 2. Validação Extra (Exigida na Ficha 7)
        if (!dto.getNewPassword().equals(dto.getConfirmationPassword())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("New password and confirmation do not match.")
                    .build();
        }

        // 3. Tenta atualizar (O Bean lança exceção se a password antiga estiver errada)
        try {
            userBean.updatePassword(username, dto.getCurrentPassword(), dto.getNewPassword());
        } catch (IllegalArgumentException e) {
            // Captura o erro de password antiga errada (lançado no Bean)
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
        return Response.ok().entity("Password changed successfully.").build();
    }
}