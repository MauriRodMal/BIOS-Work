package uy.edu.bios.ejemplos.bios_work.entidades;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "postulante")
public class Postulante extends Usuarios {

    @NotNull
    @Size(min = 8, max = 8)
    @Column(length = 8, nullable = false)
    private String cedula;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50)
    private String nombreCompleto;

    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual.")
    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @NotBlank
    @Size(max = 20)
    @Column(length = 20)
    private String departamentoResidencia;

    @Column(length = 255)
    private String nombreFoto;

    @Column(length = 255)
    private String nombreCv;

    @OneToMany(mappedBy = "postulante")
    private Set<Postulacion> postulaciones;

    public String getNombreFoto() {
        return nombreFoto;
    }

    public void setNombreFoto(String nombreFoto) {
        this.nombreFoto = nombreFoto;
    }

    public String getNombreCv() {
        return nombreCv;
    }

    public void setNombreCv(String nombreCv) {
        this.nombreCv = nombreCv;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getDepartamentoResidencia() {
        return departamentoResidencia;
    }

    public void setDepartamentoResidencia(String departamentoResidencia) {
        this.departamentoResidencia = departamentoResidencia;
    }

    public Set<Postulacion> getPostulaciones() {
        return postulaciones;
    }

    public void setPostulaciones(Set<Postulacion> postulaciones) {
        this.postulaciones = postulaciones;
    }

    public Postulante() {
        this(null, null, null, false, null, null, null, null, null, null);
    }

    public Postulante(String nombreUsu, String claveUsu, String repclaveUsu, boolean activo, String cedula, String nombreCompleto, LocalDate fechaNacimiento, String departamentoResidencia, String nombreFoto, String nombreCv) {

        super(nombreUsu, claveUsu, repclaveUsu, activo);

        this.cedula = cedula;
        this.nombreCompleto = nombreCompleto;
        this.fechaNacimiento = fechaNacimiento;
        this.departamentoResidencia = departamentoResidencia;
        this.nombreFoto = nombreFoto;
        this.nombreCv = nombreCv;

        postulaciones = new HashSet<>();
    }
}
