package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import java.util.Date;

public class ComentarioDTO {
    //region Attributes
    private int id;
    private String texto;
    private Date data;
    private boolean visibilidade;
    private String username;
    private long publicacao_id;
    //endregion

    //region Blank Contructor
    public ComentarioDTO() {
    }
    //endregion

    //region Constructor
    public ComentarioDTO(int id, String texto, Date data, boolean visibilidade, String username, long publicacao_id) {
        this.id = id;
        this.texto = texto;
        this.data = data;
        this.visibilidade = visibilidade;
        this.username = username;
        this.publicacao_id = publicacao_id;
    }
    //endregion

    //region Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }

    public boolean isVisibilidade() {
        return visibilidade;
    }

    public void setVisibilidade(boolean visibilidade) {
        this.visibilidade = visibilidade;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getPublicacao_id() {
        return publicacao_id;
    }

    public void setPublicacao_id(long publicacao_id) {
        this.publicacao_id = publicacao_id;
    }

    //endregion
}
