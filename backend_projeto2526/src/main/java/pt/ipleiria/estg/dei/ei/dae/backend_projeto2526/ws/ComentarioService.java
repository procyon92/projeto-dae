package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ComentarioDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.ComentarioBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Comentario;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

@Path("publicacoes/{id}/comentarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class ComentarioService {

    @EJB
    private ComentarioBean comentarioBean;

    @Context
    private SecurityContext securityContext;

    @POST
    public Response adicionarComentario(@PathParam("id") long publicacao_id, ComentarioDTO comentarioDTO) throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        try {
            comentarioBean.create(comentarioDTO.getTexto(), username, publicacao_id);
        } catch (MyEntityNotFoundException e) {
            throw new MyEntityNotFoundException("Ocorreu um erro");
        }
        return Response.ok().build();
    }

    @PATCH
    @Path("{idComentario}/visibilidade")
    @RolesAllowed({"Administrador", "Responsavel"})
    public Response alterarVisibilidadeComentario(@PathParam("id") long publicacao_id, @PathParam("idComentario") int comentario_id,  ComentarioDTO comentarioDTO) throws MyEntityNotFoundException {
        try{
            Comentario comentario = comentarioBean.find(comentario_id);
            comentarioBean.setVisibility(comentario.getId() ,comentarioDTO.isVisibilidade());
        }catch(MyEntityNotFoundException e){
            throw new MyEntityNotFoundException("Ocorreu um erro");
        }
        return Response.ok().build();
    }
}
