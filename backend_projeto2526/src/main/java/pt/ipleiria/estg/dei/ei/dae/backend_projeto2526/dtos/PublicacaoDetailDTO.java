package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PublicacaoDetailDTO extends PublicacaoDTO {
    private String resumo;
    private String palavrasChave;
    private List<UserDTO> autores;
    private List<TagsDTO> tags; // Faltava este!
    private List<ComentarioDTO> comentarios; // Faltava este!

    public PublicacaoDetailDTO() {
        super();
        this.autores = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.comentarios = new ArrayList<>();
    }

    public PublicacaoDetailDTO(Long id, String titulo, LocalDate dataPublicacao, String tipo, boolean confidencial, int numeroComentarios, double ratingMedia, int version, String resumo, String palavrasChave) {
        super(id, titulo, dataPublicacao, tipo, confidencial, numeroComentarios, ratingMedia, version);
        this.resumo = resumo;
        this.palavrasChave = palavrasChave;
        this.autores = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.comentarios = new ArrayList<>();
    }

    // Getters e Setters
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public String getPalavrasChave() { return palavrasChave; }
    public void setPalavrasChave(String palavrasChave) { this.palavrasChave = palavrasChave; }
    public List<UserDTO> getAutores() { return autores; }
    public void setAutores(List<UserDTO> autores) { this.autores = autores; }
    public List<TagDTO> getTags() { return tags; }
    public void setTags(List<TagDTO> tags) { this.tags = tags; }
    public List<ComentarioDTO> getComentarios() { return comentarios; }
    public void setComentarios(List<ComentarioDTO> comentarios) { this.comentarios = comentarios; }
}