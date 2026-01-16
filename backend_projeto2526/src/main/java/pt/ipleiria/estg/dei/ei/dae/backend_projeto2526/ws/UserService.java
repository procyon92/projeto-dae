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

@Path("/users")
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
    @RolesAllowed({"Administrador"}) // CORRIGIDO: Português para bater certo com a BD
    public List<UserDTO> getAllUsers(@QueryParam("role") String role) {
        if (role != null && !role.isEmpty()) {
            return UserDTO.from(userBean.findAll(role));
        }
        return UserDTO.from(userBean.findAll());
    }

    // 2. GET DETAILS
    @GET
    @Path("/{username}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getUser(@PathParam("username") String username) throws MyEntityNotFoundException {
        
        var principal = securityContext.getUserPrincipal();
        
        // Segurança: Só o Admin ou o próprio podem ver os detalhes
        if (!securityContext.isUserInRole("Administrador") && 
            !principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        User user = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(user)).build();
    }

    // 3. CREATE (Usa UserCreateDTO)
    @POST
    @RolesAllowed({"Administrador"})
    public Response create(UserCreateDTO userDTO) throws MyEntityExistsException {
        
        userBean.create(
            userDTO.getUsername(),
            userDTO.getPassword(), // Agora sim, este método existe no CreateDTO
            userDTO.getName(),
            userDTO.getEmail(),
            userDTO.getRole()
        );

        return Response.status(Response.Status.CREATED).build();
    }

    // 4. UPDATE PROFILE (Sem password)
    @PUT
    @Path("/{username}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"}) // O próprio também deve poder atualizar o nome/email
    public Response update(@PathParam("username") String username, UserDTO userDTO) 
            throws MyEntityNotFoundException {
        
        var principal = securityContext.getUserPrincipal();

        // Segurança: Admin pode mudar qualquer um. O user só pode mudar o seu.
        if (!securityContext.isUserInRole("Administrador") && 
            !principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        // Chama o método correto do Bean (apenas dados de perfil)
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
}