package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.inject.Inject; // <--- Importante para o ActivityLogBean
import jakarta.persistence.EntityNotFoundException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.persistence.OptimisticLockException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.ActivityLogDTO; // <--- Importante
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.ActivityLogBean; // <--- Importante
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.PublicacaoBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Authenticated;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PaginatedDTO; // <--- Importante

import java.util.List;
import java.util.stream.Collectors;

@Path("publicacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated // Exige token para todos os métodos
public class PublicacaoService {

    @EJB
    private PublicacaoBean publicacaoBean;

    @Inject
    private ActivityLogBean activityLogBean; // <--- INJEÇÃO DO BEAN DE LOGS

    @Context
    private SecurityContext securityContext;

    // EP14: Listagem Geral
    @GET
    @Path("/")
    @Authenticated
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getAll(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        String username = securityContext.getUserPrincipal().getName();

        String role = "";
        if (securityContext.isUserInRole("Administrador")) role = "Administrador";
        else if (securityContext.isUserInRole("Responsavel")) role = "Responsavel";
        else if (securityContext.isUserInRole("Colaborador")) role = "Colaborador";

        List<Publicacao> publicacoes = publicacaoBean.getAll(page, size, username, role);

        List<PublicacaoDTO> dtos = publicacoes.stream()
                .map(Publicacao::toDTO)
                .collect(Collectors.toList());

        return Response.ok(dtos).build();
    }

    // EP15: Detalhes
    @GET
    @Path("{id}")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getPublicacaoDetails(@PathParam("id") long id) throws MyEntityNotFoundException {
        Publicacao p = publicacaoBean.findWithDetails(id);

        if (p == null) {
            throw new MyEntityNotFoundException("Publicação não encontrada");
        }

        PublicacaoDetailDTO detailDTO = new PublicacaoDetailDTO(
                p.getId(), p.getTitulo(), p.getDataPublicacao().toString(),
                p.getTipo(), p.isConfidencial(), p.getComentarios().size(),
                0.0, p.getVersion(), p.getResumo(), p.getPalavrasChave(), p.getAreaCientifica()
        );

        detailDTO.setAutores(p.getAutores().stream().map(a -> a.getUsername()).collect(Collectors.toList()));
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

    // --- NOVO ENDPOINT DE HISTÓRICO DA PUBLICAÇÃO ---
    @GET
    @Path("{id}/historico")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getPublicacaoHistorico(
            @PathParam("id") long id,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("limit") @DefaultValue("10") int limit) throws MyEntityNotFoundException {
        
        // 1. Verificar se a publicação existe
        Publicacao p = publicacaoBean.find(id);
        if (p == null) {
            throw new MyEntityNotFoundException("Publicação não encontrada.");
        }

        // 2. Obter totais para a paginação
        long totalItems = activityLogBean.countPublicacaoLogs(id);

        // 3. Buscar logs paginados
        var logs = activityLogBean.getPublicacaoLogs(id, page, limit);
        var dtos = ActivityLogDTO.from(logs);

        // 4. Retornar PaginatedDTO
        return Response.ok(new PaginatedDTO<>(dtos, totalItems, page, limit)).build();
    }
    // ------------------------------------------------

    // EP16: Consultar "Minhas Publicações"
    @GET
    @Path("/me")
    @RolesAllowed({"Administrador", "Colaborador", "Responsavel"})
    public Response getMyPublicacoes(@Context SecurityContext securityContext) {
        String username = securityContext.getUserPrincipal().getName();

        var publicacoes = publicacaoBean.getPublicacoesByAutor(username);
        var dtos = publicacoes.stream().map(Publicacao::toDTO).toList();

        return Response.ok(dtos).build();
    }

    // EP17: Editar
    // Não te esqueças de importar esta exceção no topo do ficheiro:
    // import jakarta.persistence.OptimisticLockException;
    @PUT
    @Path("{id}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response update(@PathParam("id") Long id, PublicacaoDetailDTO pDTO) {
        // 1. Obter Username
        String username = securityContext.getUserPrincipal().getName();

        // 2. Calcular Role Manualmente (Tal como fizemos no upload, para ser seguro)
        String role = "";
        if (securityContext.isUserInRole("Administrador")) role = "Administrador";
        else if (securityContext.isUserInRole("Responsavel")) role = "Responsavel";
        else if (securityContext.isUserInRole("Colaborador")) role = "Colaborador";

        try {
            // 3. Tentar atualizar
            publicacaoBean.update(id, pDTO, username, role);

            // Sucesso
            return Response.ok().build();

        } catch (OptimisticLockException e) {
            // ERRO DE CONFLITO (409)
            // É este bloco que vai fazer o teu Frontend mostrar a mensagem correta sem fechar a janela
            return Response.status(Response.Status.CONFLICT)
                    .entity("Atenção: A publicação foi alterada por outro utilizador enquanto editavas.")
                    .build();

        } catch (SecurityException e) {
            // ERRO DE PERMISSÃO (403)
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(e.getMessage())
                    .build();

        } catch (Exception e) {
            // OUTROS ERROS (500)
            e.printStackTrace(); // Fica no log do servidor
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro interno ao atualizar a publicação.")
                    .build();
        }
    }

    // EP18: Visibilidade
    @PATCH
    @Path("{id}/visibilidade")
    @RolesAllowed({"Responsavel", "Administrador"})
    public Response toggleVisibility(@PathParam("id") Long id, @QueryParam("confidencial") boolean confidencial) {
        publicacaoBean.updateVisibility(id, confidencial);
        return Response.ok().build();
    }

    // EP20: Criar
    @POST
    @Path("/")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response create(PublicacaoDetailDTO pDTO) {
        String username = securityContext.getUserPrincipal().getName();

        // 1. Chama o Bean e recebe o objeto COMPLETO
        Publicacao novaPub = publicacaoBean.create(
                pDTO.getTitulo(),
                pDTO.getDataPublicacao(),
                pDTO.getTipo(),
                pDTO.getResumo(),
                pDTO.getPalavrasChave(),
                pDTO.isConfidencial(),
                username,
                pDTO.getAreaCientifica()
        );

        // 2. Tira o ID da nova publicação e mete no DTO
        pDTO.setId(novaPub.getId());

        // 3. Devolve o DTO ao cliente (IMPORTANTE: .entity(pDTO))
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

    // ADICIONAR AUTOR
    @POST
    @Path("{id}/autores/{username}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response adicionarAutor(@PathParam("id") Long id, @PathParam("username") String username) {
        try {
            publicacaoBean.associarAutor(id, username);
            return Response.ok().build();

        } catch (EntityNotFoundException e) {
            // Caso direto
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("O utilizador '" + username + "' não existe.")
                    .build();

        } catch (Exception e) {
            // --- AQUI ESTÁ A CORREÇÃO ---
            // Se for um EJB, o erro vem embrulhado em EJBException.
            // Vamos verificar se a causa raiz foi "EntityNotFound"
            if (e.getCause() instanceof EntityNotFoundException ||
                    e.getMessage().contains("EntityNotFound")) {

                return Response.status(Response.Status.NOT_FOUND)
                        .entity("O utilizador '" + username + "' não existe.")
                        .build();
            }

            // Caso seja outro erro qualquer (ex: erro de SQL)
            e.printStackTrace(); // Log no servidor para tu veres
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao processar pedido: " + e.getMessage())
                    .build();
        }
    }

    // REMOVER AUTOR
    @DELETE
    @Path("{id}/autores/{username}")
    @RolesAllowed({"Colaborador", "Responsavel", "Administrador"})
    public Response removerAutor(@PathParam("id") Long id, @PathParam("username") String username) {
        try {
            publicacaoBean.desassociarAutor(id, username);
            return Response.ok().build();
        } catch (EntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (IllegalStateException e) { // Para o caso de ser o último autor
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("pesquisa")
    public Response pesquisaAvancada(
            @QueryParam("ano") Integer ano,
            @QueryParam("autor") String autor,
            @QueryParam("titulo") String titulo) {

        String username = securityContext.getUserPrincipal().getName();
        String role = securityContext.isUserInRole("Administrador") ? "Administrador" :
                securityContext.isUserInRole("Responsavel") ? "Responsavel" :
                        "Colaborador";

        List<Publicacao> resultados = publicacaoBean.pesquisaAvancadaJPQL(ano, autor, titulo, username, role);

        List<PublicacaoDTO> dtos = resultados.stream()
                .map(Publicacao::toDTO)
                .collect(Collectors.toList());

        return Response.ok(dtos).build();
    }
}