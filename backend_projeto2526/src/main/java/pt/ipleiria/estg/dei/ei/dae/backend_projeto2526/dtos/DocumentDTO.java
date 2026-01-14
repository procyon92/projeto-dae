package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Document;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class DocumentDTO implements Serializable {
    private Long id;
    private String filename;
    private String mimeType;
    // NOTA: Não incluímos o 'filepath' aqui por segurança! O frontend não precisa de saber onde está no disco.

    public DocumentDTO() {
    }

    public DocumentDTO(Long id, String filename, String mimeType) {
        this.id = id;
        this.filename = filename;
        this.mimeType = mimeType;
    }

    // Converte de Entidade -> DTO
    public static DocumentDTO from(Document document) {
        return new DocumentDTO(
                document.getId(),
                document.getFilename(),
                document.getMimeType()
        );
    }

    // Converte Lista de Entidades -> Lista de DTOs
    public static List<DocumentDTO> from(List<Document> documents) {
        return documents.stream().map(DocumentDTO::from).collect(Collectors.toList());
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
}