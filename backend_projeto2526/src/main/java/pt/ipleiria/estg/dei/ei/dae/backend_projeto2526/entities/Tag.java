package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "tags",
       uniqueConstraints = {@UniqueConstraint(columnNames = "nome")})
public class Tag extends Versionable implements Serializable {
    //region Attributes
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank
    private String nome;

    @ManyToMany(mappedBy = "tags")
    private List<Publicacao> publicacoes;

    @ManyToMany
    @JoinColumn(name = "user_id")
    private List<User> users;
    //endregion

    //region Blank Constructor
    public Tag() {
    }
    //endregion

    //region Constructor
    public Tag(String nome) {
        this.nome = nome;
        this.publicacoes = new ArrayList<Publicacao>();
        this.users = new ArrayList<User>();
    }
    //endregion

    //region Getters and Setters

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Publicacao> getPublicacoes() {
        return publicacoes;
    }

    public void setPublicacoes(List<Publicacao> publicacoes) {
        this.publicacoes = publicacoes;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    //endregion

    public void addUser(User user) {
        this.users.add(user);
    }

    public void removeUser(User user) {
        this.users.remove(user);
    }

    public void addPublicacao(Publicacao publicacao) {
        this.publicacoes.add(publicacao);
    }

    public void removePublicacao(Publicacao publicacao) {
        this.publicacoes.remove(publicacao);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return id == tag.id; // As tags são iguais se o ID for igual
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
