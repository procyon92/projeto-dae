package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class UserDTO implements Serializable {

    private String username;
    
    // A password viaja aqui apenas no Login ou Criação. 
    // Nunca é enviada do servidor para o cliente (ver método from).
    private String password; 
    
    private String name;
    
    private String email;
    
    private String role; // "Administrator", "Colaborador", "Responsavel"
    
    private boolean active; // Suporte para soft-delete/suspensão

    // --- 1. Construtor Vazio (Essencial para serialização JSON) ---
    public UserDTO() {
    }

    // --- 2. Construtor Completo ---
    public UserDTO(String username, String password, String name, String email, String role, boolean active) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    // --- 3. Conversão Entity -> DTO ---
    public static UserDTO from(User user) {
        return new UserDTO(
                user.getUsername(),
                null, // SEGURANÇA: Password nunca é devolvida ao cliente
                user.getName(),
                user.getEmail(),
                // Ficha 7/4: Assume que tens classes filhas (Ex: Administrator extends User)
                // Se usares apenas uma tabela com um atributo 'role', usa user.getRole()
                user.getClass().getSimpleName(), 
                user.isActive()
        );
    }

    // --- 4. Conversão List<Entity> -> List<DTO> ---
    public static List<UserDTO> from(List<User> users) {
        return users.stream()
                .map(UserDTO::from)
                .collect(Collectors.toList());
    }

    // --- Getters e Setters ---

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}