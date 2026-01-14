package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ws;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.commons.io.IOUtils; // Se der erro aqui, avisa-me (pode faltar dep)
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.DocumentDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.DocumentBean;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Document;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Path("documents")
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
public class DocumentService {

    @EJB
    private DocumentBean documentBean;

    // Endpoint para Download
    @GET
    @Path("{id}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response download(@PathParam("id") Long id) throws IOException {
        Document document = documentBean.find(id);
        if (document == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Vai buscar o ficheiro físico ao disco
        File file = new File(document.getFilepath());
        if (!file.exists()) {
            return Response.status(Response.Status.NOT_FOUND).entity("Ficheiro físico não encontrado").build();
        }

        // Força o browser a fazer download com o nome original
        return Response.ok(file)
                .header("Content-Disposition", "attachment; filename=\"" + document.getFilename() + "\"")
                .header("Content-Type", document.getMimeType())
                .build();
    }

    // Endpoint para Upload
    @POST
    @Path("upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response upload(MultipartFormDataInput input) throws IOException {
        Map<String, List<InputPart>> uploadForm = input.getFormDataMap();

        // 1. Obter o ID da Publicação (enviado como string no form-data)
        List<InputPart> idParts = uploadForm.get("publicationId");
        if (idParts == null || idParts.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Publication ID is missing").build();
        }
        Long publicationId = Long.parseLong(idParts.get(0).getBodyAsString());

        // 2. Obter o Ficheiro
        List<InputPart> fileParts = uploadForm.get("file");
        if (fileParts == null || fileParts.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("File is missing").build();
        }

        for (InputPart inputPart : fileParts) {
            try {
                // Extrair metadados
                String filename = getFilename(inputPart.getHeaders().getFirst("Content-Disposition"));
                String mimeType = inputPart.getMediaType().toString();
                InputStream inputStream = inputPart.getBody(InputStream.class, null);

                // Chamar o EJB para gravar
                documentBean.create(inputStream, filename, mimeType, publicationId);

            } catch (Exception e) {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
            }
        }

        return Response.ok("Upload concluído com sucesso").build();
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