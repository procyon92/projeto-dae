package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "comentarios")
public class Comentario implements Serializable {
    //region Attributes
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank
    private String texto;

    private Date data_criacao;

    private boolean visibilidade;

    @ManyToOne
    private User user;

    @ManyToOne
    private Publicacao publicacao;
    //endregion

    //region Blank Constructor
    public Comentario() {
    }
    //endregion

    //region Constructor
    public Comentario(String texto, boolean visibilidade, User user, Publicacao publicacao) {
        this.texto = texto;
        this.data_criacao = new Date();
        this.visibilidade = visibilidade;
        this.user = user;
        this.publicacao = publicacao;
    }
    //endregion

    //region Getters and Setters

    public int getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Date getData_criacao() {
        return data_criacao;
    }

    public void setData_criacao(Date data_criacao) {
        this.data_criacao = data_criacao;
    }

    public boolean isVisibilidade() {
        return visibilidade;
    }

    public void setVisibilidade(boolean visibilidade) {
        this.visibilidade = visibilidade;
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

    //endregion
}
