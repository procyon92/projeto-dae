package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Colaborador;
import java.util.List;
import java.util.stream.Collectors;

public class ColaboradorDTO extends UserDTO {

    public ColaboradorDTO() {
        super();
    }

    public ColaboradorDTO(String username, String name, String email, boolean active, String photo) {
        super(username, name, email, "Colaborador", active, photo);
    }

    public static ColaboradorDTO from(Colaborador colaborador) {
        return new ColaboradorDTO(
                colaborador.getUsername(),
                colaborador.getName(),
                colaborador.getEmail(),
                colaborador.isActive(),
                colaborador.getPhoto()
        );
    }

    public static List<ColaboradorDTO> fromList(List<Colaborador> colaboradores) {
        return colaboradores.stream()
                .map(ColaboradorDTO::from)
                .collect(Collectors.toList());
    }
}