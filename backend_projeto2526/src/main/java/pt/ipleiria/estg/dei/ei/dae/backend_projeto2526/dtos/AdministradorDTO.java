package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Administrador;
import java.util.List;
import java.util.stream.Collectors;

public class AdministradorDTO extends UserDTO {

    public AdministradorDTO() {
        super();
    }

    public AdministradorDTO(String username, String name, String email, boolean active, String photo) {
        super(username, name, email, "Administrador", active, photo);
    }

    public static AdministradorDTO from(Administrador administrador) {
        return new AdministradorDTO(
                administrador.getUsername(),
                administrador.getName(),
                administrador.getEmail(),
                administrador.isActive(),
                administrador.getPhoto()
        );
    }

    public static List<AdministradorDTO> fromList(List<Administrador> administradores) {
        return administradores.stream()
                .map(AdministradorDTO::from)
                .collect(Collectors.toList());
    }
}