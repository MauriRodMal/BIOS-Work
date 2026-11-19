package uy.edu.bios.ejemplos.bios_work.entidades;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "nombreUsu", referencedColumnName = "nombreUsu")
public class Cliente extends Usuarios {

    @NotBlank
    @Size(min = 12, max = 12)
    @Column(length = 12, nullable = false)
    private String rut;

    @NotBlank
    @Size(max = 100)
    @Column(length = 100, nullable = false)
    private String nombre;

    @Size(max = 100)
    @Column(length = 100)
    private String urlWeb;

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUrlWeb() {
        return urlWeb;
    }

    public void setUrlWeb(String urlWeb) {
        this.urlWeb = urlWeb;
    }

    public Cliente() {
        this(null, null, null, false, null, null, null);
    }

    public Cliente(String nombreUsu, String claveUsu, String repclaveUsu,
            boolean activo, String rut, String nombre, String urlWeb) {

        super(nombreUsu, claveUsu, repclaveUsu, activo);

        this.rut = rut;
        this.nombre = nombre;
        this.urlWeb = urlWeb;
    }
}
