package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Entity
@Table(name = "documents")
@NamedQueries({
        @NamedQuery(
                name = "getAllDocuments",
                query = "SELECT d FROM Document d ORDER BY d.id"
        )
})
public class Document extends Versionable implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // [cite: 955]
    private Long id;

    @NotNull
    @Column(nullable = false)
    private String filename; // Nome original (ex: "tese.pdf")

    @NotNull
    @Column(nullable = false)
    private String filepath; // Caminho no disco (ex: "/opt/data/a1-b2.pdf")

    @NotNull
    @Column(nullable = false)
    private String mimeType; // Tipo de ficheiro (ex: "application/pdf")

    @ManyToOne
    @JoinColumn(name = "publication_id", nullable = false)
    @NotNull
    private Publication publication; // Associação com a Publicação

    public Document() {
    }

    public Document(String filename, String filepath, String mimeType, Publication publication) {
        this.filename = filename;
        this.filepath = filepath;
        this.mimeType = mimeType;
        this.publication = publication;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getFilepath() { return filepath; }
    public void setFilepath(String filepath) { this.filepath = filepath; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public Publication getPublication() { return publication; }
    public void setPublication(Publication publication) { this.publication = publication; }
}