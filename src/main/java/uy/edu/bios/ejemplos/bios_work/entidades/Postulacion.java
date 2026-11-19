package uy.edu.bios.ejemplos.bios_work.entidades;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "postulacion")
public class Postulacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaPostulacion;

    @ManyToOne
    @JoinColumn(name = "codigo", nullable = false)
    private OfertaTrabajo oferta;

    @ManyToOne
    @JoinColumn(name = "nombreusu", nullable = false)
    private Postulante postulante;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getFechaPostulacion() {
        return fechaPostulacion;
    }

    public void setFechaPostulacion(LocalDateTime fechaPostulacion) {
        this.fechaPostulacion = fechaPostulacion;
    }

    public OfertaTrabajo getOferta() {
        return oferta;
    }

    public void setOferta(OfertaTrabajo oferta) {
        this.oferta = oferta;
    }

    public Postulante getPostulante() {
        return postulante;
    }

    public void setPostulante(Postulante postulante) {
        this.postulante = postulante;
    }

    public Postulacion() {
        this(null, null, null, null);
    }

    public Postulacion(Integer id, LocalDateTime fechaPostulacion, OfertaTrabajo oferta, Postulante postulante) {
        this.id = id;
        this.fechaPostulacion = fechaPostulacion;
        this.oferta = oferta;
        this.postulante = postulante;
    }
}
