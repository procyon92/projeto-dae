package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.io.Serializable;

@Entity
@Table(name = "ratings",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "publicacao_id"})
        })
public class Rating extends Versionable implements Serializable {
    //region Attributes
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Min(1) @Max(5)
    private int rating;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "publicacao_id")
    private Publicacao publicacao;
    //endregion

    //region Blank Constructor
    public Rating() {
    }
    //endregion

    //region Constructor
    public Rating(int rating, User user, Publicacao publicacao) {
        this.rating = rating;
        this.user = user;
        this.publicacao = publicacao;
    }
    //endregion

    //region Getters and Setters

    public int getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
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
