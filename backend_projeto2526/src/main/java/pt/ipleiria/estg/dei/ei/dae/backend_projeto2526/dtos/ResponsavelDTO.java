package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Responsavel;
import java.util.List;
import java.util.stream.Collectors;

public class ResponsavelDTO extends UserDTO {

    public ResponsavelDTO() {
        super();
    }

    public ResponsavelDTO(String username, String name, String email, boolean active) {
        super(username, name, email, "Responsavel", active);
    }

    public static ResponsavelDTO from(Responsavel responsavel) {
        return new ResponsavelDTO(
                responsavel.getUsername(),
                responsavel.getName(),
                responsavel.getEmail(),
                responsavel.isActive()
        );
    }

    public static List<ResponsavelDTO> fromList(List<Responsavel> responsaveis) {
        return responsaveis.stream()
                .map(ResponsavelDTO::from)
                .collect(Collectors.toList());
    }
}