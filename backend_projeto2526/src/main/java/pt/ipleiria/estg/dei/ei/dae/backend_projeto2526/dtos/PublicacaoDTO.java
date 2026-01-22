package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PublicacaoDTO implements Serializable {
    private Long id;
    private String titulo;
    private String dataPublicacao;
    private TipoPublicacao tipo;
    private boolean confidencial;
    private int numeroComentarios;
    private String areaCientifica;
    private double ratingMedio;
    private int version;
    private List<String> autores;

    public PublicacaoDTO() {}

    public PublicacaoDTO(Long id, String titulo, String dataPublicacao, TipoPublicacao tipo, boolean confidencial, int numeroComentarios, double ratingMedio, String areaCientifica, int version) {
        this.id = id;
        this.titulo = titulo;
        this.dataPublicacao = dataPublicacao;
        this.tipo = tipo;
        this.confidencial = confidencial;
        this.numeroComentarios = numeroComentarios;
        this.ratingMedio = ratingMedio;
        this.version = version;
        this.areaCientifica = areaCientifica;
        this.autores = new ArrayList<>();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(String dataPublicacao) { this.dataPublicacao = dataPublicacao; }
    public TipoPublicacao getTipo() { return tipo; }
    public void setTipo(TipoPublicacao tipo) { this.tipo = tipo; }
    public boolean isConfidencial() { return confidencial; }
    public void setConfidencial(boolean confidencial) { this.confidencial = confidencial; }
    public int getNumeroComentarios() { return numeroComentarios; }
    public void setNumeroComentarios(int numeroComentarios) { this.numeroComentarios = numeroComentarios; }
    public double getRatingMedio() { return ratingMedio; }
    public void setRatingMedio(double ratingMedio) { this.ratingMedio = ratingMedio; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public String getAreaCientifica() { return areaCientifica; }
    public void setAreaCientifica(String areaCientifica) { this.areaCientifica = areaCientifica; }
    public List<String> getAutores() { return autores; }
    public void setAutores(List<String> autores) { this.autores = autores; }
}