package uy.edu.bios.ejemplos.bios_work.servicios;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import java.util.List;

public interface IServicioPostulante {

    List<Postulante> buscarPorNombreUsu(String nombreUsu);
    List<Postulante> listarTodosConPostulaciones();
    List<Postulante> listarPorCliente(String nombreCliente);
    Postulante buscar(String nomUsu);
    void agregar(Postulante postulante) throws Excepcionbioswork;
    void modificar(Postulante postulante) throws Excepcionbioswork;
    void eliminar(String postulante) throws Excepcionbioswork;
}
