package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Tag;

public class TagDTO {
    //region Attributes
    private int id;
    private String nome;
    //endregion

    //region Blank Constructor
    public TagDTO() {
    }
    //endregion

    //region Constructor
    public TagDTO(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }
    //endregion

    //region Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
    //endregion

    public static TagDTO from(Tag tag) {
        return new TagDTO(
                tag.getId(),
                tag.getNome()
        );
    }
}
