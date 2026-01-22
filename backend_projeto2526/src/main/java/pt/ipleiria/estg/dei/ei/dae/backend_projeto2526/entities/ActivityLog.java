package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs")
@NamedQueries({
    @NamedQuery(
        name = "getAllActivityLogs",
        query = "SELECT l FROM ActivityLog l ORDER BY l.timestamp DESC"
    ),
    @NamedQuery(
        name = "getUserActivityLogs",
        query = "SELECT l FROM ActivityLog l WHERE l.user.username = :username ORDER BY l.timestamp DESC"
    ),
    @NamedQuery(
        name = "getPublicacaoLogs",
        query = "SELECT l FROM ActivityLog l WHERE l.publicacao.id = :publicacaoId ORDER BY l.timestamp DESC"
    )
})
public class ActivityLog implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @NotNull
    @Column(name = "log_timestamp", nullable = false)
    private LocalDateTime timestamp;

    @NotNull
    @Column(nullable = false)
    private String type; // Exemplos: "UPLOAD", "EDICAO", "LOGIN"

    @Column(nullable = false)
    private String description;

    @ManyToOne
    @JoinColumn(name = "user_username", nullable = false)
    @NotNull
    private User user;

    @ManyToOne
    @JoinColumn(name = "publicacao_id", nullable = true) // Pode ser null (ex: log de Login)
    private Publicacao publicacao;

    // Construtor vazio exigido pelo JPA
    public ActivityLog() {
    }

    // Construtor completo (para logs de Publicações)
    public ActivityLog(String type, String description, User user, Publicacao publicacao) {
        this.timestamp = LocalDateTime.now(); // Data automática
        this.type = type;
        this.description = description;
        this.user = user;
        this.publicacao = publicacao;
    }

    // Construtor simplificado (para logs gerais, ex: Login)
    public ActivityLog(String type, String description, User user) {
        this(type, description, user, null);
    }

    // Getters e Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Publicacao getPublicacao() {
        return publicacao;
    }

    public void setPublicacao(Publicacao publicacao) {
        this.publicacao = publicacao;
    }
}