package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.TagBean;

@Path("/api/utilizadores/me/subscricoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubscricaoService {

    @EJB
    private TagBean tagBean;


    @GET
    public Response listarSubscricoes() {
        return Response.ok().build();
    }

    @POST
    public Response subscreverTag(TagDTO dto) {
        return Response.status(Response.Status.CREATED).build();
    }

    @DELETE
    @Path("tags/{idTag}")
    public Response anularSubscricao(@PathParam("idTag") Long idTag) {
        return Response.noContent().build();
    }
}
