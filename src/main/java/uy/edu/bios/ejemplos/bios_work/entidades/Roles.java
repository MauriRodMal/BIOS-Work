package uy.edu.bios.ejemplos.bios_work.entidades;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "roles")
public class Roles {

    @Id
    @NotBlank
    @Column(length = 15, nullable = false)
    private String rol;

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getRolNombre() {
        return rol;
    }

    public Roles() {
        this(null);
    }

    public Roles(String rol) {
        this.rol = rol;
    }
}
