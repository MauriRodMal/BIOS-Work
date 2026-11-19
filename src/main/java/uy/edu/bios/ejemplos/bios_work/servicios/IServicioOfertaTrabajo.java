package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;

public interface IServicioOfertaTrabajo {

    List<OfertaTrabajo> filtrarOfertas(Integer areaId, String busqueda);
    List<OfertaTrabajo> listarOfertaXArea(Integer codigoArea);
    List<OfertaTrabajo> listarPorCliente(String nombreUsu);
    List<OfertaTrabajo> listarActivos();
    OfertaTrabajo obtener(Integer codigo);
    void agregar(OfertaTrabajo otrabajo);
    void modificar(OfertaTrabajo otrabajo);
    void eliminar(Integer id) throws Excepcionbioswork;
}
