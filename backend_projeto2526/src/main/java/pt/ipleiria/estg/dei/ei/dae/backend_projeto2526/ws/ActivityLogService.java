package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ActivityLogDTO;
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
    public Response getAllSystemLogs() {
        List<ActivityLog> logs = activityLogBean.getAllLogs();
        return Response.ok(ActivityLogDTO.from(logs)).build();
    }
}