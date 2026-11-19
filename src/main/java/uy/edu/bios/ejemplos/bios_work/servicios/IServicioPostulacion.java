package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;

public interface IServicioPostulacion {

    List<Integer> obtenerIdsOfertasPostuladas(Postulante postulante);
    List<Postulante> listarPorCliente(String nombreCliente);
    List<Postulante> listarTodos();
    List<Postulacion> listarPorPostulante(Postulante postulante);
    List<Postulacion> listarPorOferta(OfertaTrabajo oferta);
    Postulacion buscarPorId(Integer idPostulacion);
    void agregar(Postulacion postulacion);
    void eliminar(Integer idPostulacion);
    boolean existe(Postulante postulante, OfertaTrabajo oferta);
}