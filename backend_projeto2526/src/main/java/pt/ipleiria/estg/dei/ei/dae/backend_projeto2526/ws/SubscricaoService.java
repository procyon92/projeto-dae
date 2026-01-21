package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.TagBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

@Path("utilizadores/me/subscricoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class SubscricaoService {

    @EJB
    private TagBean tagBean;

    @Context
    private SecurityContext securityContext;

    @GET
    public Response listarSubscricoes() {
        //String username = securityContext.getUserPrincipal().getName();
        return Response.status(Response.Status.OK).build();
    }

    @POST
    @Path("tags")
    public Response subscreverTag(TagDTO tagDTO) {
        String username = securityContext.getUserPrincipal().getName();
        try{
           tagBean.associateTagUser(tagDTO.getId(), username);
        } catch (MyEntityNotFoundException e) {
            throw new RuntimeException(e);
        }
        return Response.status(Response.Status.CREATED).build();
    }

    @DELETE
    @Path("tags/{idTag}")
    public Response anularSubscricao(@PathParam("idTag") int idTag) {
        String username = securityContext.getUserPrincipal().getName();
        try{
            tagBean.dissociateTagUser(idTag, username);
        } catch (MyEntityNotFoundException e) {
            throw new RuntimeException(e);
        }
        return Response.noContent().build();
    }
}
