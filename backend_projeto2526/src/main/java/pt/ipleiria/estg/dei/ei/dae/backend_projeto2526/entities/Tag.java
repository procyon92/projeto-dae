package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

@Entity
@Table(name = "tags",
       uniqueConstraints = {@UniqueConstraint(columnNames = "nome")})
public class Tag implements Serializable {
    //region Attributes
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank
    private String nome;
    //endregion

    //region Blank Constructor
    public Tag() {
    }
    //endregion

    //region Constructor
    public Tag(String nome) {
        this.nome = nome;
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
    //endregion
}
