package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.RatingDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.RatingBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Rating;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

@Path("ratings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class RatingService {

    @EJB
    private RatingBean ratingBean;

    @Context
    private SecurityContext securityContext;

    @POST
    @Path("{id}")
    public Response createOrUpdateRating(@PathParam("id") long publicacaoId, RatingDTO ratingDTO) throws MyConstraintViolationException, MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        try {
            Rating rating = ratingBean.findExisting(username, publicacaoId);
            ratingBean.edit(rating.getId(), ratingDTO.getValue());

        } catch (MyEntityNotFoundException e) {
            ratingBean.create(ratingDTO.getValue(), username, publicacaoId);
        }
        return Response.ok().build();
    }
}
