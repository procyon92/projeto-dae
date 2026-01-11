package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Responsavel")
public class Responsavel extends User {

    public Responsavel() {
    }

    public Responsavel(String username, String password, String name, String email) {
        super(username, password, name, email);
    }
}