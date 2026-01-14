package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos; // Ajusta o package se necessário

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

public class UserDTO implements Serializable {

    private String username;
    private String password; // Apenas para INPUT (receber do frontend)
    private String name;
    private String email;
    private String role;     // "Administrator", "Colaborador" ou "Responsavel"
    private boolean active;  // Para suportar a funcionalidade de suspender utilizadores

    // 1. Construtor Vazio (Obrigatório para JSON-B/Jackson)
    public UserDTO() {
    }

    // 2. Construtor Completo
    public UserDTO(String username, String password, String name, String email, String role, boolean active) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    // 3. Método de Conversão: Entity -> DTO
    public static UserDTO from(User user) {
        return new UserDTO(
                user.getUsername(),
                null, // IMPORTANTE: Nunca devolver a password (nem o hash) ao cliente
                user.getName(),
                user.getEmail(),
                // Truque da Ficha 7: Usa o nome da classe para definir o papel
                user.getClass().getSimpleName(), 
                true // Assumindo 'true' se ainda não tiveres o campo 'active' na Entidade (vamos adicionar a seguir)
        );
    }

    // 4. Método de Conversão: List<Entity> -> List<DTO>
    public static List<UserDTO> from(List<User> users) {
        return users.stream()
                .map(UserDTO::from)
                .collect(Collectors.toList());
    }

    // --- Getters e Setters ---

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}