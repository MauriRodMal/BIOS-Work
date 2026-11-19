package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionNoExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioOfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioPostulacion;
import uy.edu.bios.ejemplos.bios_work.repositorios.Especificaciones.OfertaTrabajoSpecifications;

@Service
public class ServicioOfertaTrabajo implements IServicioOfertaTrabajo {

    @Autowired
    private IRepositorioOfertaTrabajo repositorioOfertasTrabajo;

    @Autowired
    private IRepositorioPostulacion repositorioPostulacion;

    @Override
    public List<OfertaTrabajo> listarActivos() {

        return repositorioOfertasTrabajo.findVigentes();
    }

    @Override
    public List<OfertaTrabajo> listarOfertaXArea(Integer codigoArea) {

        return repositorioOfertasTrabajo.findByActivoTrueAndArea_codigoArea(codigoArea);
    }

    @Override
    public OfertaTrabajo obtener(Integer id) {

        return repositorioOfertasTrabajo.findById(id).orElse(null);
    }

    @Override
    public void agregar(OfertaTrabajo trabajo) {

        repositorioOfertasTrabajo.save(trabajo);
    }

    @Override
    public void modificar(OfertaTrabajo trabajo) {

        repositorioOfertasTrabajo.save(trabajo);
    }

    @Override
    @Transactional
    public void eliminar(Integer codigo) throws Excepcionbioswork {

        OfertaTrabajo trabajo = repositorioOfertasTrabajo.findById(codigo).orElse(null);

        if (trabajo == null) {
            throw new ExcepcionNoExiste("La oferta de trabajo no existe");
        }

        List<Postulacion> postulaciones = repositorioPostulacion.findByOferta(trabajo);

        if (!postulaciones.isEmpty()) {
            repositorioPostulacion.deleteAll(postulaciones);
        }

        repositorioOfertasTrabajo.delete(trabajo);
    }

    @Override
    public List<OfertaTrabajo> listarPorCliente(String nombreUsu) {

        return repositorioOfertasTrabajo.findByCliente_nombreUsu(nombreUsu);
    }

    @Override
    public List<OfertaTrabajo> filtrarOfertas(Integer areaId, String busqueda) {

        Specification<OfertaTrabajo> spec = Specification.allOf(OfertaTrabajoSpecifications.conEstadoActivo(), OfertaTrabajoSpecifications.porArea(areaId), OfertaTrabajoSpecifications.porBusqueda(busqueda));

        return repositorioOfertasTrabajo.findAll(spec);
    }
}
