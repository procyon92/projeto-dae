package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException; // Importante
import jakarta.inject.Inject;
import jakarta.persistence.EntityNotFoundException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.persistence.OptimisticLockException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.*;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.ActivityLogBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.PublicacaoBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Path("publicacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class PublicacaoService {

    @EJB
    private PublicacaoBean publicacaoBean;

    @Inject
    private ActivityLogBean activityLogBean;

    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    @Authenticated
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getAll(@QueryParam("page") @DefaultValue("1") int page, @QueryParam("size") @DefaultValue("10") int size) {
        String username = securityContext.getUserPrincipal().getName();
        String role = "";
        if (securityContext.isUserInRole("Administrador")) role = "Administrador";
        else if (securityContext.isUserInRole("Responsavel")) role = "Responsavel";
        else if (securityContext.isUserInRole("Colaborador")) role = "Colaborador";

        List<Publicacao> publicacoes = publicacaoBean.getAll(page, size, username, role);
        List<PublicacaoDTO> dtos = publicacoes.stream().map(Publicacao::toDTO).collect(Collectors.toList());
        return Response.ok(dtos).build();
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getPublicacaoDetails(@PathParam("id") long id) throws MyEntityNotFoundException {
        String username = securityContext.getUserPrincipal().getName();
        boolean isPrivileged = securityContext.isUserInRole("Administrador") ||
                securityContext.isUserInRole("Responsavel");

        Publicacao p = publicacaoBean.findWithDetails(id);
        if (p == null) throw new MyEntityNotFoundException("Publicação não encontrada");

        PublicacaoDetailDTO detailDTO = new PublicacaoDetailDTO(
                p.getId(), p.getTitulo(), p.getDataPublicacao().toString(),
                p.getTipo(), p.isConfidencial(), p.getComentarios().size(),
                p.getMediaRatings(), p.getVersion(), p.getResumo(), p.getPalavrasChave(), p.getAreaCientifica()
        );

        detailDTO.setAutores(p.getAutores().stream().map(a -> a.getUsername()).collect(Collectors.toList()));
        detailDTO.setTags(p.getTags().stream().map(t -> t.getNome()).collect(Collectors.toList()));
        List<ComentarioDTO> comentariosFiltrados = p.getComentarios().stream()
                .filter(c ->
                        c.isVisibilidade() ||             // Regra: Comentário é público
                                isPrivileged ||                   // Regra: User é Admin/Responsável
                                c.getUser().getUsername().equals(username) // Regra: User é o dono do comentário
                )
                .map(c -> c.toDTO())
                .collect(Collectors.toList());

        detailDTO.setComentarios(comentariosFiltrados);

        var logs = activityLogBean.getPublicacaoLogs(id, 1, 50);
        detailDTO.setLogs(ActivityLogDTO.from(logs));

        int meuRating = 0;
        if (p.getRatings() != null) {
            meuRating = p.getRatings().stream()
                    .filter(r -> r.getUser().getUsername().equals(username))
                    .mapToInt(r -> r.getRating())
                    .findFirst()
                    .orElse(0);
        }
        detailDTO.setRatingUtilizador(meuRating);

        if (p.getDocumentos() != null && !p.getDocumentos().isEmpty()) {
            var docsDTO = p.getDocumentos().stream()
                    .map(doc -> new pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.DocumentoDTO(
                            doc.getId(), doc.getFilename(), doc.getMimeType()))
                    .collect(Collectors.toList());
            detailDTO.setDocumentos(docsDTO);
        }

        return Response.ok(detailDTO).build();
    }

    @GET
    @Path("{id}/historico")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getPublicacaoHistorico(@PathParam("id") long id, @QueryParam("page") @DefaultValue("1") int page, @QueryParam("limit") @DefaultValue("10") int limit) throws MyEntityNotFoundException {
        Publicacao p = publicacaoBean.find(id);
        if (p == null) throw new MyEntityNotFoundException("Publicação não encontrada.");
        long totalItems = activityLogBean.countPublicacaoLogs(id);
        var logs = activityLogBean.getPublicacaoLogs(id, page, limit);
        var dtos = ActivityLogDTO.from(logs);
        return Response.ok(new PaginatedDTO<>(dtos, totalItems, page, limit)).build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getMyPublicacoes(@Context SecurityContext securityContext) {
        String username = securityContext.getUserPrincipal().getName();
        var publicacoes = publicacaoBean.getPublicacoesByAutor(username);
        var dtos = publicacoes.stream().map(Publicacao::toDTO).toList();
        return Response.ok(dtos).build();
    }

    @PUT
    @Path("{id}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response update(@PathParam("id") Long id, PublicacaoDetailDTO pDTO) {
        String username = securityContext.getUserPrincipal().getName();
        String role = "";
        if (securityContext.isUserInRole("Administrador")) role = "Administrador";
        else if (securityContext.isUserInRole("Responsavel")) role = "Responsavel";
        else if (securityContext.isUserInRole("Colaborador")) role = "Colaborador";

        try {
            publicacaoBean.update(id, pDTO, username, role);
            return Response.ok().build();
        } catch (OptimisticLockException e) {
            return Response.status(Response.Status.CONFLICT).entity("Atenção: A publicação foi alterada por outro utilizador.").build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN).entity(e.getMessage()).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erro interno.").build();
        }
    }

    @PATCH
    @Path("{id}/visibilidade")
    @RolesAllowed({"Responsavel", "Administrador"})
    public Response toggleVisibility(@PathParam("id") Long id, @QueryParam("confidencial") boolean confidencial) {
        publicacaoBean.updateVisibility(id, confidencial);
        return Response.ok().build();
    }

    @POST
    @Path("/")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response create(PublicacaoDetailDTO pDTO) {
        String username = securityContext.getUserPrincipal().getName();
        Publicacao novaPub = publicacaoBean.create(pDTO.getTitulo(), pDTO.getDataPublicacao(), pDTO.getTipo(), pDTO.getResumo(), pDTO.getPalavrasChave(), pDTO.isConfidencial(), username, pDTO.getAreaCientifica());
        pDTO.setId(novaPub.getId());
        return Response.status(Response.Status.CREATED).entity(pDTO).build();
    }

    @DELETE
    @Path("{id}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response delete(@PathParam("id") Long id) {
        String username = securityContext.getUserPrincipal().getName();
        String role = "";
        if (securityContext.isUserInRole("Administrador")) role = "Administrador";
        else if (securityContext.isUserInRole("Responsavel")) role = "Responsavel";
        else if (securityContext.isUserInRole("Colaborador")) role = "Colaborador";

        publicacaoBean.delete(id, username, role);
        return Response.ok().build();
    }

    // --- CORREÇÃO DO ADICIONAR AUTOR (ERRO 3) ---
    @POST
    @Path("{id}/autores/{username}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response adicionarAutor(@PathParam("id") Long id, @PathParam("username") String username) {
        try {
            publicacaoBean.associarAutor(id, username);
            return Response.ok().build();

        } catch (EntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT).entity(e.getMessage()).build();

        } catch (EJBException e) {
            // Desenbrulhar a exceção para ver se é EntityNotFound
            Throwable cause = getRootCause(e);
            if (cause instanceof EntityNotFoundException) {
                return Response.status(Response.Status.NOT_FOUND).entity(cause.getMessage()).build();
            }
            if (cause instanceof IllegalArgumentException) {
                return Response.status(Response.Status.CONFLICT).entity(cause.getMessage()).build();
            }

            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erro interno: " + cause.getMessage()).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erro desconhecido.").build();
        }
    }

    // Método auxiliar para encontrar a exceção verdadeira
    private Throwable getRootCause(Throwable e) {
        Throwable cause = e.getCause();
        if (cause != null && cause != e) {
            return getRootCause(cause);
        }
        return e;
    }

    @DELETE
    @Path("{id}/autores/{username}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response removerAutor(@PathParam("id") Long id, @PathParam("username") String username) {
        try {
            publicacaoBean.desassociarAutor(id, username);
            return Response.ok().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("pesquisa")
    public Response pesquisaAvancada(
            @QueryParam("autor") String autor,
            @QueryParam("titulo") String titulo,
            @QueryParam("areaCientifica") String areaCientifica,
            @QueryParam("tags") String tags,                 
            @QueryParam("keywords") String keywords,         
            @QueryParam("dataInicio") String dataInicio,     
            @QueryParam("dataFim") String dataFim,
            @QueryParam("orderBy") String orderBy // <--- NOVO: Captura a ordenação da URL
    ) {

        String username = securityContext.getUserPrincipal().getName();
        String role = securityContext.isUserInRole("Administrador") ? "Administrador" :
                securityContext.isUserInRole("Responsavel") ? "Responsavel" : "Colaborador";

        LocalDate inicio = (dataInicio != null && !dataInicio.isBlank()) ? LocalDate.parse(dataInicio) : null;
LocalDate fim = (dataFim != null && !dataFim.isBlank()) ? LocalDate.parse(dataFim) : null;

        // Chama o método atualizado do Bean passando o orderBy
        List<Publicacao> resultados = publicacaoBean.pesquisaAvancadaJPQL(
                autor, titulo, areaCientifica, tags, keywords, inicio, fim, username, role, orderBy);

        List<PublicacaoDTO> dtos = resultados.stream()
                .map(Publicacao::toDTO)
                .collect(Collectors.toList());

        return Response.ok(dtos).build();
    }


    @POST
    @Path("{id}/ratings")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response adicionarRating(@PathParam("id") Long id, pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.RatingDTO ratingDTO) {
        String username = securityContext.getUserPrincipal().getName();
        try {
            publicacaoBean.adicionarRating(id, ratingDTO.getValue(), username);
            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
}