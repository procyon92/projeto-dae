package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import org.hibernate.Hibernate; 
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserDTO implements Serializable {

    private String username;
    private String name;
    private String email;
    private String role; 
    private boolean active;
    private List<TagDTO> subscribedTags = new ArrayList<>();
    
    // --- NOVO CAMPO ---
    private String photo; 
    // ------------------

    public UserDTO() {
    }

    public UserDTO(String username, String name, String email, String role, boolean active, String photo) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
        this.photo = photo;
    }

    // --- Construtor Atualizado ---
    public UserDTO(String username, String name, String email, String role, boolean active, String photo, List<TagDTO> subscribedTags) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
        this.photo = photo;
        this.subscribedTags = subscribedTags;
    }

    // --- Conversão Entity -> DTO ---
    public static UserDTO from(User user) {
        List<TagDTO> tagsDTO = new ArrayList<>();
        if (user.getSubscribedTags() != null) {
            tagsDTO = user.getSubscribedTags().stream()
                    .map(tag -> new TagDTO(tag.getId(), tag.getNome()))
                    .collect(Collectors.toList());
        }

        return new UserDTO(
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                Hibernate.getClass(user).getSimpleName(), 
                user.isActive(),
                user.getPhoto(), // Mapeia o nome do ficheiro da Entidade para o DTO
                tagsDTO
        );
    }

    // --- Conversão List<Entity> -> List<DTO> ---
    public static List<UserDTO> from(List<User> users) {
        return users.stream()
                .map(UserDTO::from)
                .collect(Collectors.toList());
    }

    // --- Getters e Setters ---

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

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
}