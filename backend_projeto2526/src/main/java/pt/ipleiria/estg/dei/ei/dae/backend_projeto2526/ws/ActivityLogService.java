package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ActivityLogDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PaginatedDTO; // <--- Importante
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.ActivityLogBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.ActivityLog;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.util.List;

@Path("/historico")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class ActivityLogService {

    @EJB
    private ActivityLogBean activityLogBean;

    // Apenas o Administrador pode ver o log global de todo o sistema
    @GET
    @Path("/")
    @RolesAllowed({"Administrador"})
    public Response getAllSystemLogs(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("limit") @DefaultValue("20") int limit) { // Logs costumam ver-se em listas maiores (ex: 20 ou 50)
        
        // 1. Saber o total para calcular páginas
        long totalItems = activityLogBean.countAll();

        // 2. Buscar a fatia de dados
        List<ActivityLog> logs = activityLogBean.getAllLogs(page, limit);
        
        // 3. Converter para DTOs
        List<ActivityLogDTO> dtos = ActivityLogDTO.from(logs);

        // 4. Embrulhar no PaginatedDTO
        PaginatedDTO<ActivityLogDTO> paginatedResponse = new PaginatedDTO<>(
            dtos,
            totalItems,
            page,
            limit
        );

        return Response.ok(paginatedResponse).build();
    }
}