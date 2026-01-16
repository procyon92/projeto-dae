package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import org.hibernate.Hibernate; // Necessário para resolver o Proxy
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class UserDTO implements Serializable {

    private String username;
    // REMOVIDO: private String password; -> Regra de Ouro: Segurança por Design
    private String name;
    private String email;
    private String role; // Administrator, Member, etc.
    private boolean active; // Requisito do Enunciado (Soft-delete)

    // --- 1. Construtor Vazio ---
    public UserDTO() {
    }

    // --- 2. Construtor Completo (Sem password) ---
    public UserDTO(String username, String name, String email, String role, boolean active) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    // --- 3. Conversão Entity -> DTO ---
    public static UserDTO from(User user) {
        return new UserDTO(
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                // CORREÇÃO CRÍTICA (Ficha 7):
                // Garante que obtemos o nome real da classe e não o do Proxy do Hibernate
                Hibernate.getClass(user).getSimpleName(), 
                user.isActive()
        );
    }

    // --- 4. Conversão List<Entity> -> List<DTO> ---
    public static List<UserDTO> from(List<User> users) {
        return users.stream()
                .map(UserDTO::from)
                .collect(Collectors.toList());
    }

    // --- Getters e Setters (Sem getPassword/setPassword) ---
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}