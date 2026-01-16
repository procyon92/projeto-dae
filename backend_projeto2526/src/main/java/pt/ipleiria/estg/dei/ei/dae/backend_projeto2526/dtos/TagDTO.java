package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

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
}
