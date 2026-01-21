package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.glassfish.jaxb.runtime.v2.runtime.output.SAXOutput;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.DocumentoBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.LLMBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Documento;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.TokenIssuer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Path("documents")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
public class DocumentoService {

    @EJB
    private DocumentoBean documentoBean;

    @Inject
    private AuthService authService;

    @Context
    private SecurityContext securityContext;

    @EJB
    private LLMBean llmBean;

    // Endpoint para Download
    @GET
    @Path("{id}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response download(@PathParam("id") Long id) throws IOException {
        try {
            Documento documento = documentoBean.findForDownload(id);
            if (documento == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            // Vai buscar o ficheiro físico ao disco
            File file = new File(documento.getFilepath());
            if (!file.exists()) {
                return Response.status(Response.Status.NOT_FOUND).entity("Ficheiro físico não encontrado").build();
            }

            // Força o browser a fazer download com o nome original
            return Response.ok(file)
                    .header("Content-Disposition", "attachment; filename=\"" + documento.getFilename() + "\"")
                    .header("Content-Type", documento.getMimeType())
                    .build();
        } catch (SecurityException e) {
            // O Bean bloqueou o acesso (ex: confidencial)
            return Response.status(Response.Status.FORBIDDEN).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    // Endpoint para Upload
    @POST
    @Path("upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response upload(MultipartFormDataInput input, @HeaderParam("Authorization") String authHeader) throws IOException {
        Map<String, List<InputPart>> uploadForm = input.getFormDataMap();

        // 1. Validar Token Manualmente (visto que tens lógica manual no Service)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        String token = authHeader.substring("Bearer".length()).trim();
        String usernameLogado = TokenIssuer.validateToken(token);
        if (usernameLogado == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("Token inválido").build();
        }

        // 2. Extrair o ID da Publicação (CRUCIAL: Isto estava a faltar!)
        List<InputPart> idParts = uploadForm.get("publicationId");
        if (idParts == null || idParts.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Publication ID is missing").build();
        }
        // Cuidado: O corpo vem como stream, temos de converter para String
        Long publicationId;
        try {
            publicationId = Long.parseLong(idParts.get(0).getBodyAsString());
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid Publication ID format").build();
        }

        // 3. Processar o Ficheiro
        List<InputPart> fileParts = uploadForm.get("file");
        if (fileParts == null || fileParts.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("File is missing").build();
        }

        for (InputPart inputPart : fileParts) {
            try {
                // Extrair metadados
                String filename = getFilename(inputPart.getHeaders().getFirst("Content-Disposition"));
                String mimeType = inputPart.getMediaType().toString(); // <--- Precisamos disto para o Bean
                InputStream inputStream = inputPart.getBody(InputStream.class, null);

                // 4. CHAMAR O BEAN COM A ASSINATURA CORRETA (Bean exige: Stream, nome, mime, id, user)
                documentoBean.create(inputStream, filename, mimeType, publicationId, usernameLogado);

            } catch (Exception e) {
                e.printStackTrace(); // Para veres no log se falhar
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
            }
        }

        return Response.ok("Upload concluído com sucesso").build();
    }

    @POST
    @Path("{id}/summary")
    @Produces(MediaType.TEXT_PLAIN)
    public Response generateSummary(@PathParam("id") Long id) {
        try {
            // 1. Buscar metadados do documento
            Documento documento = documentoBean.find(id);
            if (documento == null) {
                return Response.status(Response.Status.NOT_FOUND).entity("Documento não encontrado").build();
            }

            // 2. Chamar a IA
            String summary = llmBean.generateSummaryFromPdf(documento.getFilepath());
            documentoBean.updatePublicacaoSummary(documento.getId(), summary);

            // 3. Devolver
            return Response.ok(summary).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao gerar resumo: " + e.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    @RolesAllowed({"Membro", "Reponsavel", "Administrador"})
    public Response delete(@PathParam("id") Long id) {
        try {
            documentoBean.delete(id);
            return Response.noContent().build(); // 204 No Content é o standard para deletes com sucesso
        }catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN).entity(e.getMessage()).build();
        } catch (IllegalArgumentException e) {
            // Se o documento não existir
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("Erro ao apagar documento.").build();
        }
    }

    // Método auxiliar para extrair o nome do ficheiro do header HTTP
    private String getFilename(String contentDispositionHeader) {
        String[] elements = contentDispositionHeader.split(";");
        for (String element : elements) {
            if (element.trim().startsWith("filename")) {
                return element.substring(element.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "unknown.file";
    }
}