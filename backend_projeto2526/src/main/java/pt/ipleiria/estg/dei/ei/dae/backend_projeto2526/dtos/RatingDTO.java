package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

public class RatingDTO {
    //region Attributes
    private int id;
    private int value;
    private String username;
    private long publicacao_id;
    //endregion

    //region Blank Contructor
    public RatingDTO() {
    }
    //endregion

    //region Constructor
    public RatingDTO(int id, int value, String username, long publicacao_id) {
        this.id = id;
        this.value = value;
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

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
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
