package uy.edu.bios.ejemplos.bios_work.entidades;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "area")
public class Area {

    @Id
    @NotNull
    @Positive(message = "El código del área debe ser un número positivo.")
    @Column(nullable = false)
    private Integer codigoArea;

    @NotBlank
    @Size(max = 30)
    @Column(length = 30, nullable = false)
    private String nombre;

    public Integer getCodigoArea() {
        return codigoArea;
    }

    public void setCodigoArea(Integer codigoArea) {
        this.codigoArea = codigoArea;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    
    public Area() {
        this(null, null);
    }

    public Area(Integer codigoArea, String nombre) {
        this.codigoArea = codigoArea;
        this.nombre = nombre;
       
    }
}
