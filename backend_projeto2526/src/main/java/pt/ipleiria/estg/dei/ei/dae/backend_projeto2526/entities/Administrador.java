package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Administrador") 
public class Administrador extends User { 

    public Administrador() {
    }

    public Administrador(String username, String password, String name, String email) {
        super(username, password, name, email);
    }
}