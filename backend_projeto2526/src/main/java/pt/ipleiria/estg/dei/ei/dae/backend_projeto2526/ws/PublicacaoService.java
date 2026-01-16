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
@Authenticated // Garante que o utilizador tem um token válido (Ficha 6)
public class PublicacaoService {

    @EJB
    private PublicacaoBean publicacaoBean;

    @Context
    private SecurityContext securityContext;

    // EP14: Listagem Geral (com suporte a paginação e filtros via QueryParams)
    @GET
    @Path("/")
    @RolesAllowed({"Membro", "Responsavel"})
    public Response getAllPublicacoes(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        // O Bean deve retornar a lista filtrada (não confidenciais para membros)
        var publicacoes = publicacaoBean.getAll(page, size);
        List<PublicacaoDTO> dtos = publicacoes.stream()
                .map(Publicacao::toDTO)
                .collect(Collectors.toList());

        return Response.ok(dtos).build();
    }

    // EP15: Consultar Detalhes de uma Publicação
    @GET
    @Path("{id}")
    @RolesAllowed({"Membro", "Responsavel"})
    public Response getPublicacaoDetails(@PathParam("id") Long id) {
        Publicacao p = publicacaoBean.find(id);
        if (p == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("Publicação não encontrada").build();
        }
        return Response.ok(p.toDetailDTO()).build();
    }

    // EP16: Consultar "Minhas Publicações" (Baseado no utilizador autenticado)
    @GET
    @Path("me")
    @RolesAllowed({"Membro"})
    public Response getMyPublicacoes() {
        String username = securityContext.getUserPrincipal().getName();
        var publicacoes = publicacaoBean.getPublicacoesByAutor(username);
        return Response.ok(publicacoes.stream().map(Publicacao::toDTO).collect(Collectors.toList())).build();
    }

    // EP17: Editar Conteúdo (Resumo/Tags) - Regra: Apenas o Autor pode editar
    @PUT
    @Path("{id}")
    @RolesAllowed({"Membro", "Responsavel"})
    public Response update(@PathParam("id") Long id, PublicacaoDetailDTO pDTO) {
        try {
            String username = securityContext.getUserPrincipal().getName();
            publicacaoBean.update(id, pDTO, username);
            return Response.ok().build();
        } catch (OptimisticLockException e) {
            // REAÇÃO EXIGIDA: Devolver 409 para o Nuxt mostrar o alerta vermelho
            return Response.status(Response.Status.CONFLICT)
                    .entity(e.getMessage())
                    .build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    // EP18: Alterar Estado de Visibilidade (Confidencial/Público)
    @PATCH
    @Path("{id}/visibilidade")
    @RolesAllowed({"Responsavel"})
    public Response toggleVisibility(@PathParam("id") Long id, @QueryParam("confidencial") boolean confidencial) {
        publicacaoBean.updateVisibility(id, confidencial);
        return Response.ok().build();
    }

    // EP19: Consultar Publicações Ocultas/Confidenciais
    @GET
    @Path("confidenciais")
    @RolesAllowed({"Responsavel"})
    public Response getConfidencialPublicacoes() {
        var confidenciais = publicacaoBean.getConfidenciais();
        return Response.ok(confidenciais.stream().map(Publicacao::toDTO).collect(Collectors.toList())).build();
    }

    @DELETE
    @Path("{id}")
    @RolesAllowed({"Membro", "Responsavel"}) // Primeiro nível de filtro
    public Response delete(@PathParam("id") Long id) {
        try {
            publicacaoBean.delete(id);
            return Response.ok().build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN) // Erro 403
                    .entity(e.getMessage())
                    .build();
        }
    }

    @POST
    @Path("/")
    @RolesAllowed({"Membro"})
    public Response create(PublicacaoDetailDTO pDTO) {
        String username = securityContext.getUserPrincipal().getName();
        publicacaoBean.create(
                pDTO.getTitulo(),
                pDTO.getDataPublicacao(),
                pDTO.getTipo(),
                pDTO.getResumo(),
                pDTO.getPalavrasChave(),
                pDTO.isConfidencial(),
                pDTO.getAreaCientifica(),
                username // <--- Faltava passar o username aqui!
        );
        return Response.status(Response.Status.CREATED).build();
    }
}