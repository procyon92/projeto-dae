package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.PermitAll;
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
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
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
    @PermitAll
    public Response getAll(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size,
            @Context SecurityContext securityContext) {

        String username = null;
        if (securityContext.getUserPrincipal() != null) {
            username = securityContext.getUserPrincipal().getName();
        }

        List<Publicacao> publicacoes = publicacaoBean.getAll(page, size, username);

        // Conversão direta aqui:
        List<PublicacaoDTO> dtos = publicacoes.stream()
                .map(Publicacao::toDTO)
                .collect(Collectors.toList());

        return Response.ok(dtos).build();
    }

    // EP15: Detalhes - Todos os roles podem ver
    @GET
    @Path("{id}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getPublicacaoDetails(@PathParam("id") long id) throws MyEntityNotFoundException {
        Publicacao p = publicacaoBean.findWithDetails(id);

        if (p == null) {
            throw new MyEntityNotFoundException("Publicação não encontrada");
        }

        // Criar o DTO Detail
        PublicacaoDetailDTO detailDTO = new PublicacaoDetailDTO(
                p.getId(), p.getTitulo(), p.getDataPublicacao().toString(),
                p.getTipo(), p.isConfidencial(), p.getComentarios().size(),
                0.0, p.getVersion(), p.getResumo(), p.getPalavrasChave(), p.getAreaCientifica()
        );

        // Preencher as listas (Convertendo Entidades para Strings conforme o teu DTO)
        detailDTO.setAutores(p.getAutores().stream().map(a -> a.getName()).collect(Collectors.toList()));
        detailDTO.setTags(p.getTags().stream().map(t -> t.getNome()).collect(Collectors.toList()));
        detailDTO.setComentarios(p.getComentarios().stream().map(c -> c.getTexto()).collect(Collectors.toList()));

        if (p.getDocumentos() != null && !p.getDocumentos().isEmpty()) {
            var docsDTO = p.getDocumentos().stream()
                    .map(doc -> new pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.DocumentoDTO(
                            doc.getId(),
                            doc.getFilename(),
                            doc.getMimeType()))
                    .collect(Collectors.toList());

            detailDTO.setDocumentos(docsDTO);
        }

        return Response.ok(detailDTO).build();
    }

    // EP16: Consultar "Minhas Publicações"
    @GET
    @Path("/me")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"}) // ESSENCIAL
    public Response getMyPublicacoes(@Context SecurityContext securityContext) {
        // O SecurityContext obtém automaticamente o utilizador do Token JWT
        String username = securityContext.getUserPrincipal().getName();

        var publicacoes = publicacaoBean.getPublicacoesByAutor(username);

        // Converte para DTO
        var dtos = publicacoes.stream().map(Publicacao::toDTO).toList();

        return Response.ok(dtos).build();
    }

    // EP17: Editar - Colaborador (as suas) ou Responsavel/Admin (todas)
    @PUT
    @Path("{id}/editar")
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

    // EP20: Criar
    @POST
    @Path("/")
    @RolesAllowed({"Colaborador, Responsavel, Administrador"})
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