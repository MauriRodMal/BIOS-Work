package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import uy.edu.bios.ejemplos.bios_work.entidades.Area;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;

public interface IServicioArea {    

    List<Area> listar();
    Area buscarArea(Integer codigoArea);
    void agregar(Area area) throws Excepcionbioswork;
    void modificar(Area area) throws Excepcionbioswork;
    void eliminar(Integer codigoArea) throws Excepcionbioswork;
}
