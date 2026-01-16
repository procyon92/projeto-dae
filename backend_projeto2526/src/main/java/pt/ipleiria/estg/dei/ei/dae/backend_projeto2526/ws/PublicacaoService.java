package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.PublicacaoBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.util.List;
import java.util.stream.Collectors;

@Path("publicacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated // Exige token para todos os métodos
public class PublicacaoService {

    @EJB
    private PublicacaoBean publicacaoBean;

    @Context
    private SecurityContext securityContext;

    // EP14: Listagem Geral - Todos os roles podem ver
    @GET
    @Path("/")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getAllPublicacoes(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        var publicacoes = publicacaoBean.getAll(page, size);
        List<PublicacaoDTO> dtos = publicacoes.stream()
                .map(Publicacao::toDTO)
                .collect(Collectors.toList());

        return Response.ok(dtos).build();
    }

    // EP15: Detalhes - Todos os roles podem ver
    @GET
    @Path("{id}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getPublicacaoDetails(@PathParam("id") Long id) {
        Publicacao p = publicacaoBean.find(id);
        if (p == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("Publicação não encontrada").build();
        }
        return Response.ok(p.toDetailDTO()).build();
    }

    // EP16: Consultar "Minhas Publicações" - Apenas Colaboradores
    @GET
    @Path("me")
    @RolesAllowed({"Colaborador, Responsavel, Administrador"})
    public Response getMyPublicacoes() {
        String username = securityContext.getUserPrincipal().getName();
        var publicacoes = publicacaoBean.getPublicacoesByAutor(username);
        return Response.ok(publicacoes.stream().map(Publicacao::toDTO).collect(Collectors.toList())).build();
    }

    // EP17: Editar - Colaborador (as suas) ou Responsavel/Admin (todas)
    @PUT
    @Path("{id}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response update(@PathParam("id") Long id, PublicacaoDetailDTO pDTO) {
        try {
            String username = securityContext.getUserPrincipal().getName();
            publicacaoBean.update(id, pDTO, username);
            return Response.ok().build();
        } catch (OptimisticLockException e) {
            return Response.status(Response.Status.CONFLICT).entity(e.getMessage()).build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN).entity(e.getMessage()).build();
        }
    }

    // EP18: Visibilidade - Apenas Responsavel ou Admin
    @PATCH
    @Path("{id}/visibilidade")
    @RolesAllowed({"Responsavel", "Administrador"})
    public Response toggleVisibility(@PathParam("id") Long id, @QueryParam("confidencial") boolean confidencial) {
        publicacaoBean.updateVisibility(id, confidencial);
        return Response.ok().build();
    }

    // EP19: Consultar Ocultas - Apenas Responsavel ou Admin
    @GET
    @Path("confidenciais")
    @RolesAllowed({"Responsavel", "Administrador"})
    public Response getConfidencialPublicacoes() {
        var confidenciais = publicacaoBean.getConfidenciais();
        return Response.ok(confidenciais.stream().map(Publicacao::toDTO).collect(Collectors.toList())).build();
    }

    // EP20: Criar - Apenas Colaboradores
    @POST
    @Path("/")
    @RolesAllowed({"Colaborador"})
    public Response create(PublicacaoDetailDTO pDTO) {
        String username = securityContext.getUserPrincipal().getName();
        publicacaoBean.create(
                pDTO.getTitulo(),
                pDTO.getDataPublicacao(), // Agora como String no DTO
                pDTO.getTipo(),
                pDTO.getResumo(),
                pDTO.getPalavrasChave(),
                pDTO.isConfidencial(),
                pDTO.getAreaCientifica(),
                username
        );
        return Response.status(Response.Status.CREATED).build();
    }

    @DELETE
    @Path("{id}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response delete(@PathParam("id") Long id) {
        try {
            publicacaoBean.delete(id);
            return Response.ok().build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN).entity(e.getMessage()).build();
        }
    }
}