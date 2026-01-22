package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import java.io.Serializable;

public class UserRoleDTO implements Serializable {

    private String username;
    private String role;

    public UserRoleDTO() {
    }

    public UserRoleDTO(String username, String role) {
        this.username = username;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}