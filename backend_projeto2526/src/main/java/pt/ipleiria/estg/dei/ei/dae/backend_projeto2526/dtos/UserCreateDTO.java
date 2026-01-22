package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import jakarta.validation.constraints.NotBlank;

// Estende UserDTO para herdar nome, email, username, role
public class UserCreateDTO extends UserDTO {

    @NotBlank
    private String password;

    public UserCreateDTO() {
    }

    public UserCreateDTO(String username, String password, String name, String email, String role, String photo) {
        // Passamos 'true' no active por defeito na criação, ou ajustas conforme lógica
        super(username, name, email, role, true, photo); 
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}