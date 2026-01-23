package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ActivityLogDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PaginatedDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserCreateDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserRoleDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserImportDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.ActivityLogBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.ActivityLog;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Path("/utilizadores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated 
public class UserService {

    @EJB
    private UserBean userBean;

    @Inject
    private ActivityLogBean activityLogBean; // Mantemos para LEITURA dos logs

    @Context
    private SecurityContext securityContext;

    // 1. GET ALL (COM PAGINAÇÃO)
    @GET
    @RolesAllowed({"Administrador"})
    public Response getAllUsers(
            @QueryParam("role") String role,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("limit") @DefaultValue("10") int limit) {
        
        if (role != null && !role.isEmpty()) {
            return Response.ok(UserDTO.from(userBean.findAll(role))).build();
        }

        long totalItems = userBean.count();
        List<User> users = userBean.findAll(page, limit);
        List<UserDTO> userDTOS = UserDTO.from(users);

        PaginatedDTO<UserDTO> paginatedResponse = new PaginatedDTO<>(
            userDTOS, 
            totalItems, 
            page, 
            limit
        );

        return Response.ok(paginatedResponse).build();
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

        User user = userBean.findWithSubscriptions(username);
        return Response.ok(UserDTO.from(user)).build();
    }


    // --- ENDPOINTS DE LEITURA DE HISTÓRICO (Mantidos) ---

    @GET
    @Path("/me/historico")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getMyHistorico(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("limit") @DefaultValue("10") int limit) {
        
        String username = securityContext.getUserPrincipal().getName();
        
        long total = activityLogBean.countUserLogs(username);
        List<ActivityLog> logs = activityLogBean.getUserLogs(username, page, limit);
        List<ActivityLogDTO> dtos = ActivityLogDTO.from(logs);
        
        return Response.ok(new PaginatedDTO<>(dtos, total, page, limit)).build();
    }

    @GET
    @Path("/{username}/historico")
    @RolesAllowed({"Administrador"})
    public Response getUserHistorico(
            @PathParam("username") String username,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("limit") @DefaultValue("10") int limit) {
        
        if (userBean.find(username) == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("Utilizador não encontrado").build();
        }

        long total = activityLogBean.countUserLogs(username);
        List<ActivityLog> logs = activityLogBean.getUserLogs(username, page, limit);
        List<ActivityLogDTO> dtos = ActivityLogDTO.from(logs);
        
        return Response.ok(new PaginatedDTO<>(dtos, total, page, limit)).build();
    }

    // --- ESCRITA (Logs removidos) ---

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
        // LOG REMOVIDO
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
        // LOG REMOVIDO
        return Response.ok().build();
    }

    // 5. TOGGLE STATUS
    @POST
    @Path("/{username}/status")
    @RolesAllowed({"Administrador"})
    public Response toggleUserStatus(@PathParam("username") String username)
            throws MyEntityNotFoundException {

        userBean.toggleActive(username);
        // LOG REMOVIDO
        return Response.ok().entity("User status changed").build();
    }

    // 6. MY PROFILE
    @GET
    @Path("/me")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getMyProfile() throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        User user = userBean.findWithSubscriptions(username);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(UserDTO.from(user)).build();
    }

    // 7. DELETE USER
    @DELETE
    @Path("/{username}")
    @RolesAllowed({"Administrador"})
    public Response deleteUser(@PathParam("username") String username)
            throws MyEntityNotFoundException, MyConstraintViolationException {

        User userToDelete = userBean.findOrFail(username);
        String adminUsername = securityContext.getUserPrincipal().getName();

        if (adminUsername.equals(username)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("Não pode apagar a sua própria conta.").build();
        }
        
        userBean.remove(username);
        return Response.ok().entity("User deleted").build();
    }

    // 8. FOTOS DE PERFIL
    @POST
    @Path("/{username}/foto")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response uploadPhoto(@PathParam("username") String username, MultipartFormDataInput input) 
            throws IOException, MyEntityNotFoundException {
        
        String authenticatedUser = securityContext.getUserPrincipal().getName();
        if (!securityContext.isUserInRole("Administrador") && !authenticatedUser.equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        Map<String, List<InputPart>> uploadForm = input.getFormDataMap();
        List<InputPart> inputParts = uploadForm.get("file"); 

        if (inputParts == null || inputParts.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("No file uploaded").build();
        }

        for (InputPart inputPart : inputParts) {
            try {
                MultivaluedMap<String, String> header = inputPart.getHeaders();
                String filename = getFileName(header);
                InputStream inputStream = inputPart.getBody(InputStream.class, null);

                userBean.uploadPhoto(username, filename, inputStream);
                // LOG REMOVIDO
                return Response.ok("Upload success").build();

            } catch (Exception e) {
                e.printStackTrace();
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Error uploading file").build();
            }
        }
        
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @GET
    @Path("/{username}/foto")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @PermitAll 
    public Response downloadPhoto(@PathParam("username") String username) throws MyEntityNotFoundException {
        
        File file = userBean.getPhoto(username);
        
        if (file != null) {
            String filename = file.getName();
            return Response.ok(file)
                    .header("Content-Disposition", "inline; filename=\"" + filename + "\"")
                    .build();
        }
        
        return Response.status(Response.Status.NOT_FOUND).entity("Photo not found").build();
    }

    // 9. IMPORTAÇÃO CSV
    @POST
    @Path("/import")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed({"Administrador"})
    public Response importUsers(MultipartFormDataInput input) {
        try {
            Map<String, List<InputPart>> uploadForm = input.getFormDataMap();
            List<InputPart> inputParts = uploadForm.get("file"); 

            if (inputParts == null || inputParts.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST).entity("No file uploaded").build();
            }

            InputPart part = inputParts.get(0);
            InputStream inputStream = part.getBody(InputStream.class, null);

            UserImportDTO result = userBean.importUsers(inputStream);
            // LOG REMOVIDO
            return Response.ok(result).build();

        } catch (IOException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erro ao ler ficheiro: " + e.getMessage()).build();
        }
    }

    // 10. ALTERAR ROLE
    @PATCH
    @Path("/{username}/role")
    @RolesAllowed({"Administrador"})
    public Response changeRole(@PathParam("username") String username, UserRoleDTO dto) 
            throws MyEntityNotFoundException {
        
        if (!username.equals(dto.getUsername())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Inconsistência entre URL e Body").build();
        }

        userBean.changeRole(username, dto.getRole());
        // LOG REMOVIDO
        return Response.ok().build();
    }

    @POST
    @Path("/subscricoes/{tagId}")
    @Authenticated
    @Consumes(MediaType.WILDCARD)
    public Response subscribe(@PathParam("tagId") int tagId) throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        userBean.subscribeTag(username, tagId);
        return Response.ok().build();
    }

    @DELETE
    @Path("/subscricoes/{tagId}")
    @Authenticated
    @Consumes(MediaType.WILDCARD)
    public Response unsubscribe(@PathParam("tagId") int tagId) throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        userBean.unsubscribeTag(username, tagId);
        return Response.ok().build();
    }
    
    // UTILS
    private String getFileName(MultivaluedMap<String, String> header) {
        String[] contentDisposition = header.getFirst("Content-Disposition").split(";");
        for (String filename : contentDisposition) {
            if ((filename.trim().startsWith("filename"))) {
                String[] name = filename.split("=");
                return name[1].trim().replaceAll("\"", "");
            }
        }
        return "unknown";
    }
}