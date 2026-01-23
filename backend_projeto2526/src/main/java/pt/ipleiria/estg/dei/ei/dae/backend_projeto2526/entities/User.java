package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "email" })
})
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
@NamedQueries({
        @NamedQuery(name = "getAllUsers", query = "SELECT u FROM User u ORDER BY u.name"),
        @NamedQuery(name = "findUserByEmail", query = "SELECT u FROM User u WHERE u.email = :email"),
        @NamedQuery(name = "findUserByResetToken", query = "SELECT u FROM User u WHERE u.resetToken = :token")
})
public abstract class User implements Serializable {

    @Id
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    // --- NOVOS CAMPOS PARA RECUPERAÇÃO DE PASSWORD ---
    @Column(name = "reset_token")
    private String resetToken;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "reset_token_expiry")
    private Date resetTokenExpiry;
    // -------------------------------------------------

    // --- NOVO CAMPO PARA FOTO DE PERFIL (Funcionalidade Extra) ---
    // Guarda apenas o nome do ficheiro (ex: "joao_123456.png")
    @Column(name = "photo")
    private String photo;
    // -------------------------------------------------------------

    @Version
    private long version;

    @ManyToMany(mappedBy = "users") // "users" é o nome da lista na entidade Tag
    private List<Tag> subscribedTags = new ArrayList<>();

    public User() {
    }

    public User(String username, String password, String name, String email) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.active = true;
        this.subscribedTags = new ArrayList<>();
    }

    // --- Getters e Setters Existentes ---

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    // --- Getters e Setters para Recuperação de Password ---

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public Date getResetTokenExpiry() {
        return resetTokenExpiry;
    }

    public void setResetTokenExpiry(Date resetTokenExpiry) {
        this.resetTokenExpiry = resetTokenExpiry;
    }

    public List<Tag> getSubscribedTags() {
        return subscribedTags;
    }

    public void setSubscribedTags(List<Tag> subscribedTags) {
        this.subscribedTags = subscribedTags;
    }

    public void addSubscribedTag(Tag tag) {
        if (!subscribedTags.contains(tag)) {
            subscribedTags.add(tag);
            tag.getUsers().add(this); // Mantém coerência bidirecional em memória
        }
    }

    public void removeSubscribedTag(Tag tag) {
        if (subscribedTags.contains(tag)) {
            subscribedTags.remove(tag);
            tag.getUsers().remove(this);
        }
    }

    // --- Getters e Setters para Foto de Perfil ---

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    // ---------------------------------------------

    // --- HashCode e Equals ---

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        User user = (User) o;
        return Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }
}