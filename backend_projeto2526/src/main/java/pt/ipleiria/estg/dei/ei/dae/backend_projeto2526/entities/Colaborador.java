package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Colaborador")
public class Colaborador extends User {

    public Colaborador() {
    }

    public Colaborador(String username, String password, String name, String email) {
        super(username, password, name, email);
    }
}