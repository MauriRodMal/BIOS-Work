package uy.edu.bios.ejemplos.bios_work.entidades;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuarios {

    @Id
    @NotBlank
    @Size(min = 3, max = 15)
    @Column(length = 15, nullable = false)
    private String nombreUsu;

    @NotBlank
    @Column(length = 100, nullable = false)
    private String claveUsu;

    @Transient
    @JsonIgnore
    private String repclaveUsu;

    private boolean activo;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "rol", nullable = false)
    private Roles rol;

    public String getNombreUsu() {
        return nombreUsu;
    }

    public void setNombreUsu(String nombreUsu) {
        this.nombreUsu = nombreUsu;
    }

    public String getClaveUsu() {
        return claveUsu;
    }

    public void setClaveUsu(String claveUsu) {
        this.claveUsu = claveUsu;
    }

    public String getRepclaveUsu() {
        return repclaveUsu;
    }

    public void setRepclaveUsu(String repclaveUsu) {
        this.repclaveUsu = repclaveUsu;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Roles getRol() {
        return rol;
    }

    public void setRol(Roles rol) {
        this.rol = rol;
    }

    public Usuarios() {
        this(null, null, null, false);
    }

    public Usuarios(String nombreUsu, String claveUsu, String repclaveUsu, boolean activo) {
        
        this.nombreUsu = nombreUsu;
        this.claveUsu = claveUsu;
        this.repclaveUsu = repclaveUsu;
        this.activo = activo;
    }
}
