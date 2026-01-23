package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "publicacoes")
@NamedQueries({
        @NamedQuery(
                name = "getAllPublicacoes",
                query = "SELECT p FROM Publicacao p ORDER BY p.dataPublicacao DESC"
        )
})
public class Publicacao implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @NotNull
    private String titulo;

    @NotNull
    @PastOrPresent(message = "A data de publicação não pode ser superior à data atual") // Instrução Técnica
    @Column(name = "data_publicacao")
    private LocalDate dataPublicacao;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TipoPublicacao tipo;

    @NotBlank
    @Lob
    @Column(columnDefinition = "TEXT")
    private String resumo;

    // --- CORREÇÃO AQUI ---
    // List<String> requer @ElementCollection para criar uma tabela auxiliar automática
    @ElementCollection
    @CollectionTable(name = "publicacao_palavras_chave", joinColumns = @JoinColumn(name = "publicacao_id"))
    @Column(name = "palavra_chave")
    private List<String> palavrasChave;

    @NotNull
    private boolean confidencial;

    // --- RELACIONAMENTOS ---

    @NotEmpty(message = "A publicação deve ter pelo menos um autor") // Instrução Técnica
    @ManyToMany
    @JoinTable(name = "publicacao_autores")
    private List<User> autores;

    @NotBlank(message = "A área científica é obrigatória")
    private String areaCientifica;

    // Relação com Comentários (Ficha 4)
    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comentario> comentarios;

    // Relação com Ratings como Entidade (Ficha 4)
    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings;

    @ManyToMany
    @JoinTable(name = "publicacao_tags",
            joinColumns = @JoinColumn(name = "publicacao_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private List<Tag> tags;

    private int ratingUtilizador;

    @Version
    private int version;

    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Documento> documentos = new ArrayList<>();

    public Publicacao() {
        this.autores = new ArrayList<>();
        this.comentarios = new ArrayList<>();
        this.ratings = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.confidencial = false;
    }

    public Publicacao(String titulo, LocalDate dataPublicacao, TipoPublicacao tipo, String resumo, List<String> palavrasChave, boolean confidencial, String areaCientifica) {
        this();
        // Validação Manual Programática
        if (dataPublicacao != null && dataPublicacao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de publicação não pode ser futura.");
        }
        this.titulo = titulo;
        this.dataPublicacao = dataPublicacao;
        this.tipo = tipo;
        this.resumo = resumo;
        this.palavrasChave = palavrasChave;
        this.confidencial = confidencial;
        this.areaCientifica = areaCientifica;
        this.ratingUtilizador = 0;
    }

    // --- MÉTODOS DE CÁLCULO (O que vai para o DTO) ---

    public int getNumeroComentarios() {
        return comentarios.size();
    }

    public double getMediaRatings() {
        if (ratings == null || ratings.isEmpty()) {
            return 0.0;
        }
        try {
            return ratings.stream()
                    .filter(r -> r != null) // Garante que não processa ratings nulos
                    .mapToDouble(r -> r.getRating()) // Confirma se o getter é este mesmo!
                    .average()
                    .orElse(0.0);
        } catch (Exception e) {
            return 0.0; // Se houver erro no cálculo, devolve 0 em vez de Erro 500
        }
    }

    // --- GETTERS E SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public LocalDate getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDate dataPublicacao) { this.dataPublicacao = dataPublicacao; }
    public TipoPublicacao getTipo() { return tipo; }
    public void setTipo(TipoPublicacao tipo) { this.tipo = tipo; }
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public List<String> getPalavrasChave() { return palavrasChave; }
    public void setPalavrasChave(List<String> palavrasChave) { this.palavrasChave = palavrasChave; }
    public boolean isConfidencial() { return confidencial; }
    public void setConfidencial(boolean confidencial) { this.confidencial = confidencial; }
    public List<User> getAutores() { return autores; }
    public void setAutores(List<User> autores) { this.autores = autores; }
    public List<Tag> getTags() { return tags; }
    public void setTags(List<Tag> tags) { this.tags = tags; }
    public List<Comentario> getComentarios() { return comentarios; }
    public List<Rating> getRatings() { return ratings; }
    public int getVersion() { return version; }
    public String getAreaCientifica() { return areaCientifica; }
    public void setAreaCientifica(String areaCientifica) { this.areaCientifica = areaCientifica; }
    public int getRatingUtilizador() { return ratingUtilizador; }
    public void setRatingUtilizador(int ratingUtilizador) { this.ratingUtilizador = ratingUtilizador; }


    public PublicacaoDTO toDTO() {
        // 1. Evitar erro nos comentários (Lazy)
        int numComentarios = 0;
        if (Hibernate.isInitialized(this.comentarios) && this.comentarios != null) {
            numComentarios = this.comentarios.size();
        }

        // 2. Extrair autores se estiverem carregados
        List<String> nomesAutores = new ArrayList<>();
        if (Hibernate.isInitialized(this.autores) && this.autores != null) {
            // Usa o getUsername() ou getName() conforme o que usas no Nuxt
            nomesAutores = this.autores.stream()
                    .map(User::getUsername)
                    .toList();
        }

        // 3. Criar o DTO (Garante que o construtor do PublicacaoDTO aceita a lista no fim)
        PublicacaoDTO dto = new PublicacaoDTO(
                this.id,
                this.titulo,
                this.dataPublicacao != null ? this.dataPublicacao.toString() : "",
                this.tipo,
                this.confidencial,
                numComentarios,
                getMediaRatings(),
                this.areaCientifica,
                this.version
        );

        dto.setAutores(nomesAutores); // Define os autores no DTO base
        return dto;
    }

    public PublicacaoDetailDTO toDetailDTO() {
        // 1. Criamos o DTO de detalhe com os dados base e os dados extra (resumo e palavrasChave)
        PublicacaoDetailDTO dto = new PublicacaoDetailDTO(
                this.id,
                this.titulo,
                this.dataPublicacao.toString(),
                this.tipo,
                this.confidencial,
                this.getNumeroComentarios(),
                this.getMediaRatings(),
                this.version,
                this.resumo,
                this.palavrasChave,
                this.areaCientifica
        );

        // 2. Transformamos a lista de objetos User numa lista de nomes (Strings) para o DTO
        this.autores.forEach(a -> dto.getAutores().add(a.getName()));

        // 3. Transformamos a lista de objetos Tag numa lista de nomes (Strings) para o DTO
        this.tags.forEach(t -> dto.getTags().add(t.getNome())); // Assumindo que Tag tem getNome()

        // 4. Se tivere s DTOs para comentários, podes adicioná-los aqui também:
        dto.setComentarios(
                this.comentarios.stream()
                        .map(c -> c.toDTO()) // <--- AQUI: Converte a entidade Comentario para ComentarioDTO
                        .collect(Collectors.toList())
        );
        return dto;
    }

    // Adiciona isto no fundo da classe Publicacao.java, antes do fecho da chaveta }

    public void addAutor(User autor) {
        if (!autores.contains(autor)) {
            autores.add(autor);
        }
    }

    public void removeAutor(User autor) {
        autores.remove(autor);
    }

    public List<Documento> getDocumentos() { return documentos; }

    public void setDocumentos(List<Documento> documentos) { this.documentos = documentos; }

    public void addDocument(Documento documento) {
        documentos.add(documento);
        documento.setPublicacao(this);
    }

    public void removeDocument(Documento documento) {
        documentos.remove(documento);
        documento.setPublicacao(null);
    }

    public void addTag(Tag tag) {
        tags.add(tag);
        tag.getPublicacoes().add(this); // keep both sides in sync
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
        tag.getPublicacoes().remove(this);
    }
}