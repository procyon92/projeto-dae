package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.PublicacaoBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.TagBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

@Path("publicacoes/{id}/tags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PublicacaoTagService {

    @EJB
    private TagBean tagBean;

    @EJB
    private PublicacaoBean publicacaoBean;

    @POST
    public Response associarTag(@PathParam("id") Long publicacaoId, TagDTO tagDTO) {
        try{
            tagBean.associateTagPublicacao(tagDTO.getId(), publicacaoId);
        } catch (MyEntityNotFoundException e) {
            throw new RuntimeException(e);
        }

        return Response.ok().build();
    }

    @DELETE
    @Path("{idTag}")
    @RolesAllowed({"Administrador", "Responsavel"})
    public Response desassociarTag(@PathParam("id") Long publicacaoId, @PathParam("idTag") int tagId) throws MyEntityNotFoundException {
        try{
            tagBean.dissociateTagPublicacao(tagId, publicacaoId);
        }catch(MyEntityNotFoundException e){
            throw new RuntimeException(e);
        }
        return Response.noContent().build();
    }
}
