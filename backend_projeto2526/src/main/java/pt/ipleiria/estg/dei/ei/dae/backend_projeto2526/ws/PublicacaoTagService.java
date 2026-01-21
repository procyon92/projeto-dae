package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.ejb.EJB;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.TagBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

public class PublicacaoTagService {

    @EJB
    private TagBean tagBean;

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
    @Path("{id}/{idTag}")
    public Response desassociarTag(@PathParam("id") Long publicacaoId, @PathParam("idTag") int tagId) throws MyEntityNotFoundException {
        try{
            tagBean.dissociateTagPublicacao(tagId, publicacaoId);
        }catch(MyEntityNotFoundException e){
            throw new RuntimeException(e);
        }
        return Response.noContent().build();
    }
}
