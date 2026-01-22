package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.inject.Inject; // Importante para injetar o ActivityLogBean
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ActivityLogDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserCreateDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.ActivityLogBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.ActivityLog;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.util.List;

@Path("/utilizadores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class UserService {

    @EJB
    private UserBean userBean;

    @Inject
    private ActivityLogBean activityLogBean;

    @Context
    private SecurityContext securityContext;

    // 1. GET ALL
    @GET
    @RolesAllowed({"Administrador"})
    public Response getAllUsers(@QueryParam("role") String role) {
        List<User> users = (role != null && !role.isEmpty()) ?
                userBean.findAll(role) :
                userBean.findAll();

        return Response.ok(UserDTO.from(users)).build();
    }

    // 2. GET DETAILS
    @GET
    @Path("/{username}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getUser(@PathParam("username") String username) throws MyEntityNotFoundException {
        var principal = securityContext.getUserPrincipal();

        if (!securityContext.isUserInRole("Administrador") &&
            !principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).entity("Acesso negado").build();
        }

        User user = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(user)).build();
    }

    // --- NOVOS ENDPOINTS DE HISTÓRICO ---

    // 2.1 MEU HISTÓRICO
    @GET
    @Path("/me/historico")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getMyHistorico() {
        String username = securityContext.getUserPrincipal().getName();
        List<ActivityLog> logs = activityLogBean.getUserLogs(username);
        return Response.ok(ActivityLogDTO.from(logs)).build();
    }

    // 2.2 HISTÓRICO DE OUTRO USER (Admin Only)
    @GET
    @Path("/{username}/historico")
    @RolesAllowed({"Administrador"})
    public Response getUserHistorico(@PathParam("username") String username) {
        // Verifica se o user existe antes de buscar logs
        if (userBean.find(username) == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("Utilizador não encontrado").build();
        }

        List<ActivityLog> logs = activityLogBean.getUserLogs(username);
        return Response.ok(ActivityLogDTO.from(logs)).build();
    }

    // ------------------------------------

    // 3. CREATE
    @POST
    @RolesAllowed({"Administrador"})
    public Response create(UserCreateDTO userDTO) throws MyEntityExistsException, MyEntityNotFoundException {
        userBean.create(
            userDTO.getUsername(),
            userDTO.getPassword(),
            userDTO.getName(),
            userDTO.getEmail(),
            userDTO.getRole()
        );

        // LOG: Ação do Administrador
        User admin = userBean.find(securityContext.getUserPrincipal().getName());
        if (admin != null) {
            activityLogBean.create(admin, "CRIACAO_USER", "Criou o utilizador: " + userDTO.getUsername());
        }

        return Response.status(Response.Status.CREATED).build();
    }

    // 4. UPDATE PROFILE
    @PUT
    @Path("/{username}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response update(@PathParam("username") String username, UserDTO userDTO)
            throws MyEntityNotFoundException {

        var principal = securityContext.getUserPrincipal();
        String authenticatedUser = principal.getName();

        if (!securityContext.isUserInRole("Administrador") &&
            !authenticatedUser.equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.updateUser(
            username,
            userDTO.getName(),
            userDTO.getEmail()
        );

        // LOG: Depende de quem fez a alteração
        User actor = userBean.find(authenticatedUser);
        if (actor != null) {
            String msg = authenticatedUser.equals(username) 
                ? "Atualizou o seu próprio perfil." 
                : "Atualizou o perfil do utilizador: " + username;
                
            activityLogBean.create(actor, "ATUALIZACAO_PERFIL", msg);
        }

        return Response.ok().build();
    }

    // 5. TOGGLE STATUS
    @POST
    @Path("/{username}/status")
    @RolesAllowed({"Administrador"})
    public Response toggleUserStatus(@PathParam("username") String username)
            throws MyEntityNotFoundException {

        userBean.toggleActive(username); // Supondo que este método retorna void

        // LOG: Ação do Administrador
        User admin = userBean.find(securityContext.getUserPrincipal().getName());
        if (admin != null) {
            activityLogBean.create(admin, "ALTERACAO_ESTADO", "Alterou o estado (Ativo/Inativo) de: " + username);
        }

        return Response.ok().entity("User status changed").build();
    }

    // 6. MY PROFILE
    @GET
    @Path("/me")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getMyProfile() throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        User user = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(user)).build();
    }

    // 7. DELETE USER
    @DELETE
    @Path("/{username}")
    @RolesAllowed({"Administrador"})
    public Response deleteUser(@PathParam("username") String username)
            throws MyEntityNotFoundException {

        User userToDelete = userBean.findOrFail(username);
        String adminUsername = securityContext.getUserPrincipal().getName();

        // Regra de Ouro: Nunca apagar o próprio administrador logado
        if (adminUsername.equals(username)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("Não pode apagar a sua própria conta.").build();
        }

        // LOG: Temos de registar na conta do ADMIN que ele apagou alguém.
        // Não podemos registar na conta do user apagado porque ele vai deixar de existir.
        User admin = userBean.find(adminUsername);
        
        userBean.remove(username); // Remove o utilizador e os seus logs (cascade)

        if (admin != null) {
            activityLogBean.create(admin, "REMOCAO_USER", "Apagou o utilizador: " + username);
        }

        return Response.ok().entity("User deleted").build();
    }
}