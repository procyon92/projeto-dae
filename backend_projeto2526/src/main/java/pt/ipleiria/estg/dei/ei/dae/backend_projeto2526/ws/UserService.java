package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserCreateDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.util.List;

@Path("/utilizadores") // CORREÇÃO: Alinhado com o enunciado (era /users)
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class UserService {

    @EJB
    private UserBean userBean;

    @Context
    private SecurityContext securityContext;

    // 1. GET ALL
    @GET
    @RolesAllowed({"Administrador"})
    public Response getAllUsers(@QueryParam("role") String role) {
        // Sugestão: Retornar Response.ok(...) permite adicionar headers de paginação no futuro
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

        // Validação correta baseada na Ficha 7
        if (!securityContext.isUserInRole("Administrador") &&
            !principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).entity("Acesso negado").build();
        }

        User user = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(user)).build();
    }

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
        // Retorna 201 Created
        return Response.status(Response.Status.CREATED).build();
    }

    // 4. UPDATE PROFILE
    @PUT
    @Path("/{username}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response update(@PathParam("username") String username, UserDTO userDTO) 
            throws MyEntityNotFoundException {
        
        var principal = securityContext.getUserPrincipal();

        if (!securityContext.isUserInRole("Administrador") && 
            !principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        userBean.updateUser(
            username,
            userDTO.getName(),
            userDTO.getEmail()
        );

        return Response.ok().build();
    }

    // 5. TOGGLE STATUS
    @POST
    @Path("/{username}/status")
    @RolesAllowed({"Administrador"})
    public Response toggleUserStatus(@PathParam("username") String username) 
            throws MyEntityNotFoundException {
            
        userBean.toggleActive(username);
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

    // 7. DELETE USER (EP10 - Remover um utilizador)
    @DELETE
    @Path("/{username}")
    @RolesAllowed({"Administrador"})
    public Response deleteUser(@PathParam("username") String username) 
            throws MyEntityNotFoundException {
        
        User user = userBean.findOrFail(username);
        
        // Regra de Ouro: Nunca apagar o próprio administrador logado
        if (securityContext.getUserPrincipal().getName().equals(username)) {
            return Response.status(Response.Status.CONFLICT)
                   .entity("Não pode apagar a sua própria conta.").build();
        }

        userBean.remove(username); // Precisas de criar este método no Bean
        
        return Response.ok().entity("User deleted").build();
    }
}