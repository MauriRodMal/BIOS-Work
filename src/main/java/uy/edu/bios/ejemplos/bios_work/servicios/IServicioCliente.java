package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import uy.edu.bios.ejemplos.bios_work.entidades.Cliente;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;

public interface IServicioCliente {

    List<Cliente> listar();
    Cliente obtener(String nombreUsu);
    Cliente obtenerxrut(String rut);
    void agregar(Cliente cliente) throws Excepcionbioswork;
    void modificar(Cliente cliente) throws Excepcionbioswork;
    void eliminar(String nombreUsu) throws Excepcionbioswork;
}
