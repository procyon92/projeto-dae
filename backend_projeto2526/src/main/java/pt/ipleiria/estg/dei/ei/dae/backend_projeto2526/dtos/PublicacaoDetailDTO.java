package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Comentario;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PublicacaoDetailDTO extends PublicacaoDTO {
    private String resumo;
    private int ratingUtilizador;
    private List<String> palavrasChave;
    private List<String> tags; // Faltava este!
    private List<ComentarioDTO> comentarios; // Faltava este!
    private List<DocumentoDTO> documentos;
    private List<ActivityLogDTO> logs; // Adicionado para o histórico

    public PublicacaoDetailDTO() {
        super();
        this.palavrasChave = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.comentarios = new ArrayList<>();
        this.logs = new ArrayList<>(); // Inicialização
    }

    public PublicacaoDetailDTO(Long id, String titulo, String dataPublicacao, TipoPublicacao tipo, boolean confidencial, int numeroComentarios, double ratingMedia, int version, String resumo, List<String> palavrasChave, String areaCientifica) {
        super(id, titulo, dataPublicacao, tipo, confidencial, numeroComentarios, ratingMedia, areaCientifica, version);
        this.resumo = resumo;
        this.ratingUtilizador = 0;
        this.palavrasChave = palavrasChave;
        this.tags = new ArrayList<>();
        this.comentarios = new ArrayList<>();
        this.documentos = new ArrayList<>();
        this.logs = new ArrayList<>(); // Inicialização
    }

    // Getters e Setters
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public List<String> getPalavrasChave() { return palavrasChave; }
    public void setPalavrasChave(List<String> palavrasChave) { this.palavrasChave = palavrasChave; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public List<ComentarioDTO> getComentarios() { return comentarios; }
    public void setComentarios(List<ComentarioDTO> comentarios) { this.comentarios = comentarios; }
    public List<DocumentoDTO> getDocumentos() { return documentos; }
    public void setDocumentos(List<DocumentoDTO> documentos) { this.documentos = documentos; }
    public int getRatingUtilizador() { return ratingUtilizador; }
    public void setRatingUtilizador(int ratingUtilizador) { this.ratingUtilizador = ratingUtilizador; }
    
    public List<ActivityLogDTO> getLogs() { return logs; }
    public void setLogs(List<ActivityLogDTO> logs) { this.logs = logs; }
}