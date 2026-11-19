package uy.edu.bios.ejemplos.bios_work.entidades;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ofertatrabajo")
public class OfertaTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer codigo;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaPublicacion;

    @NotNull
    @Future
    @Column(nullable = false)
    private LocalDate fechaCierre;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50)
    private String titulo;

    @NotBlank
    @Size(min = 50, max = 200)
    @Column(length = 200)
    private String descDetallada;

    @NotNull
    @Min(value = 1)
    private Integer puestoVacante;

    private boolean activo;

    @ManyToOne
    @JoinColumn(name = "nombreUsu", nullable = false)
    private Cliente cliente;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "codigoArea", nullable = false)
    private Area area;

    @OneToMany(mappedBy = "oferta")
    private Set<Postulacion> postulaciones;

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public LocalDate getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDate fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescDetallada() {
        return descDetallada;
    }

    public void setDescDetallada(String descDetallada) {
        this.descDetallada = descDetallada;
    }

    public Integer getPuestoVacante() {
        return puestoVacante;
    }

    public void setPuestoVacante(Integer puestoVacante) {
        this.puestoVacante = puestoVacante;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public Set<Postulacion> getPostulaciones() {
        return postulaciones;
    }

    public void setPostulaciones(Set<Postulacion> postulaciones) {
        this.postulaciones = postulaciones;
    }

    public OfertaTrabajo() {
        this(null, null, null, null, null, true, null, null, null, null);
    }

    public OfertaTrabajo(Integer codigo, LocalDateTime fechaPublicacion, LocalDate fechaCierre, String titulo, String descDetallada, boolean activo, Integer puestoVacante, Cliente cliente, Area area, Set<Postulacion> postulaciones) {

        this.codigo = codigo;
        this.fechaPublicacion = fechaPublicacion;
        this.fechaCierre = fechaCierre;
        this.titulo = titulo;
        this.descDetallada = descDetallada;
        this.puestoVacante = puestoVacante;
        this.activo = activo;
        this.cliente = cliente;
        this.area = area;
        this.postulaciones = postulaciones;
    }
}
