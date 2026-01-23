package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.TagDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.TagBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.util.List;

@Path("tags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class TagService {

    @EJB
    private TagBean tagBean;

    @GET
    public List<TagDTO> findAll() {
        return tagBean.findAll()
                .stream()
                .map(t->new TagDTO(t.getId(), t.getNome()))
                .toList();
    }

    //region Create
    @POST
    @Path("/")
    @RolesAllowed({"Administrador", "Responsavel"})
    public Response createTag(TagDTO tagDTO) throws MyEntityExistsException, MyEntityNotFoundException {
        tagBean.create(tagDTO.getNome());
        Tag newTag = tagBean.findByName(tagDTO.getNome());
        return Response.status(Response.Status.CREATED)
                .entity(TagDTO.from(newTag))
                .build();
    }
    //endregion

    //region Delete Tag
    @DELETE
    @Path("{id}")
    @RolesAllowed({"Administrador", "Responsavel"})
    public Response deleteTag(@PathParam("id") int id) throws MyConstraintViolationException, MyEntityNotFoundException, MyEntityExistsException {
        tagBean.delete(id);
        return Response.status(Response.Status.NO_CONTENT).build();
    }
    //endregion

}
