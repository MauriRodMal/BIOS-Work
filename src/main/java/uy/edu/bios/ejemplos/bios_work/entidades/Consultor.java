package uy.edu.bios.ejemplos.bios_work.entidades;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "consultor")
@PrimaryKeyJoinColumn(name = "nombreUsu", referencedColumnName = "nombreUsu")
public class Consultor extends Usuarios {

    public Consultor() {
        this(null, null, null, false);
    }

    public Consultor(String nombreUsu, String claveUsu, String repclaveUsu, boolean activo) {
        super(nombreUsu, claveUsu, repclaveUsu, activo);
    }
}
