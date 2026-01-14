package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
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
@Authenticated // Ficha 7: Garante que todos os pedidos aqui exigem Token válido
public class UserService {

    @EJB
    private UserBean userBean;

    @Context
    private SecurityContext securityContext;

    // 1. Obter todos os utilizadores (Com filtro opcional de Role)
    @GET
    @RolesAllowed({"Administrator"})
    public List<UserDTO> getAllUsers(@QueryParam("role") String role) {
        // Se 'role' vier preenchido na URL (?role=Colaborador), filtra.
        // Se vier null, devolve todos.
        if (role != null && !role.isEmpty()) {
            return UserDTO.from(userBean.findAll(role));
        }
        return UserDTO.from(userBean.findAll());
    }

    // 2. Obter detalhes de um utilizador
    @GET
    @Path("/{username}")
    @RolesAllowed({"Administrator", "Member"}) // Admins ou o próprio utilizador
    public Response getUser(@PathParam("username") String username) throws MyEntityNotFoundException {
        
        // Segurança Extra: Um Membro só pode ver o seu próprio perfil
        var principal = securityContext.getUserPrincipal();
        
        if (!securityContext.isUserInRole("Administrator") && 
            !principal.getName().equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        User user = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(user)).build();
    }

    // 3. Criar Novo Utilizador (Gestão de Admin)
    @POST
    @RolesAllowed({"Administrator"}) // Apenas Admin cria outros utilizadores no backoffice
    public Response create(UserDTO userDTO) throws MyEntityExistsException {
        
        // Delega a lógica de criação (incluindo Hash e switch de Role) para o Bean
        userBean.create(
            userDTO.getUsername(),
            userDTO.getPassword(),
            userDTO.getName(),
            userDTO.getEmail(),
            userDTO.getRole() // Importante: O DTO traz o papel (Administrator, Colaborador, etc.)
        );

        return Response.status(Response.Status.CREATED).build();
    }

    // 4. Atualizar Utilizador
    @PUT
    @Path("/{username}")
    @RolesAllowed({"Administrator"}) 
    public Response update(@PathParam("username") String username, UserDTO userDTO) 
            throws MyEntityNotFoundException {
        
        // Validação de segurança básica: O username da URL deve bater certo com o do corpo?
        // Neste caso, ignoramos o do corpo e usamos o da URL para garantir integridade.
        
        userBean.update(
            username,
            userDTO.getPassword(), // Pode vir null/vazio se não for para alterar
            userDTO.getName(),
            userDTO.getEmail()
        );

        return Response.ok().build();
    }

    // 5. Suspender / Ativar Utilizador (Toggle Status)
    // Requisito do Enunciado: "ativar e desativar"
    @POST
    @Path("/{username}/status")
    @RolesAllowed({"Administrator"})
    public Response toggleUserStatus(@PathParam("username") String username) 
            throws MyEntityNotFoundException {
            
        userBean.toggleActive(username);
        
        // Retorna ok. O frontend depois atualiza a lista visualmente.
        return Response.ok().entity("User status changed").build();
    }
    
    // 6. Endpoint Auxiliar para retornar o perfil do utilizador logado (Útil para o Frontend)
    @GET
    @Path("/me")
    public Response getMyProfile() throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        User user = userBean.findOrFail(username);
        return Response.ok(UserDTO.from(user)).build();
    }
}