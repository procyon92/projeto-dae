package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PublicacaoDetailDTO extends PublicacaoDTO {
    private String resumo;
    private String palavrasChave;
    private List<String> autores;
    private List<String> tags; // Faltava este!
    private List<String> comentarios; // Faltava este!

    public PublicacaoDetailDTO() {
        super();
        this.autores = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.comentarios = new ArrayList<>();
    }

    public PublicacaoDetailDTO(Long id, String titulo, LocalDate dataPublicacao, TipoPublicacao tipo, boolean confidencial, int numeroComentarios, double ratingMedia, int version, String resumo, String palavrasChave, String areaCientifica) {
        super(id, titulo, dataPublicacao, tipo, confidencial, numeroComentarios, ratingMedia, areaCientifica, version);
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
    public List<String> getAutores() { return autores; }
    public void setAutores(List<String> autores) { this.autores = autores; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public List<String> getComentarios() { return comentarios; }
    public void setComentarios(List<String> comentarios) { this.comentarios = comentarios; }
}