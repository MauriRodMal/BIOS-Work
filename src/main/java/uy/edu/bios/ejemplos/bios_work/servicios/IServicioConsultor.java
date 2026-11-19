package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import uy.edu.bios.ejemplos.bios_work.entidades.Consultor;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;

public interface IServicioConsultor {

    List<Consultor> buscar(String criterio);
    Consultor obtener(String nombreUsuario);
    void agregar(Consultor consultor) throws Excepcionbioswork;
    void modificar(Consultor consultor) throws Excepcionbioswork;
    void eliminar(String nombreUsuario) throws Excepcionbioswork;
}
