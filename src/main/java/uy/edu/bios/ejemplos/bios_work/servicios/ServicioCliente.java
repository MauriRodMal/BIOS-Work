package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uy.edu.bios.ejemplos.bios_work.entidades.Cliente;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.entidades.Roles;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionNoExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioCliente;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioOfertaTrabajo;

@Service
public class ServicioCliente implements IServicioCliente {

    @Autowired
    private IRepositorioCliente repositorioClientes;

    @Autowired
    private IRepositorioOfertaTrabajo repositorioOfertaTrabajo;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Cliente> listar() {

        return repositorioClientes.findByActivoTrue();
    }

    @Override
    public Cliente obtener(String nombreUsu) {

        return repositorioClientes.findById(nombreUsu).orElse(null);
    }

    @Override
    public Cliente obtenerxrut(String rut) {

        return repositorioClientes.findByRutAndActivoTrue(rut);
    }

    @Override
    public void agregar(Cliente cliente) throws Excepcionbioswork {

        Cliente clienteExistente = repositorioClientes.findByRut(cliente.getRut());

        if (clienteExistente != null) {
            throw new ExcepcionExiste("El cliente ya está registrado y activo.");
        }

        Roles rolCliente = entityManager.getReference(Roles.class, "Cliente");

        cliente.setRol(rolCliente);
        cliente.setActivo(true);

        repositorioClientes.save(cliente);
    }

    @Override
    public void modificar(Cliente cliente) throws Excepcionbioswork {

        Cliente existe = repositorioClientes.findById(cliente.getNombreUsu()).orElse(null);

        if (existe == null) {
            throw new ExcepcionNoExiste("El cliente no existe");
        }

        existe.setRut(cliente.getRut());
        existe.setNombre(cliente.getNombre());
        existe.setUrlWeb(cliente.getUrlWeb());
        existe.setClaveUsu(cliente.getClaveUsu());

        repositorioClientes.save(existe);
    }

    @Override
    @Transactional
    public void eliminar(String nombreUsu) throws Excepcionbioswork {

        Cliente cliente = repositorioClientes.findById(nombreUsu).orElse(null);

        if (cliente == null) {
            throw new ExcepcionNoExiste("El cliente no existe");
        }

        List<OfertaTrabajo> ofertas = repositorioOfertaTrabajo.findByCliente_nombreUsu(nombreUsu);

        if (ofertas.isEmpty()) {
            repositorioClientes.deleteById(nombreUsu);

        } else {

            for (OfertaTrabajo oferta : ofertas) {
                oferta.setActivo(false);
                repositorioOfertaTrabajo.save(oferta);
            }

            cliente.setActivo(false);
            repositorioClientes.save(cliente);
        }
    }
}
