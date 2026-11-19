package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import uy.edu.bios.ejemplos.bios_work.entidades.Consultor;
import uy.edu.bios.ejemplos.bios_work.entidades.Roles;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionNoExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionTieneAsociado;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioConsultor;

@Service
public class ServicioConsultor implements IServicioConsultor {

    @Autowired
    private IRepositorioConsultor repositorioConsultor;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Consultor> buscar(String criterio) {

        if (criterio == null || criterio.trim().isEmpty()) {
            return repositorioConsultor.findAll();
        } else {
            return repositorioConsultor.findByNombreUsuContainingIgnoreCase(criterio);
        }
    }

    @Override
    public void agregar(Consultor consultor) throws Excepcionbioswork {

        Consultor consultorExistente = repositorioConsultor.findById(consultor.getNombreUsu()).orElse(null);

        if (consultorExistente != null) {
            throw new ExcepcionExiste("El consultor ya existe.");
        }

        Roles rolConsultor = entityManager.getReference(Roles.class, "Consultor");

        consultor.setRol(rolConsultor);
        consultor.setActivo(true);

        repositorioConsultor.save(consultor);
    }

    @Override
    public Consultor obtener(String nombreUsuario) {

        return repositorioConsultor.findById(nombreUsuario).orElse(null);
    }

    @Override
    public void modificar(Consultor consultor) throws Excepcionbioswork {

        Consultor consultorBd = repositorioConsultor.findById(consultor.getNombreUsu()).orElse(null);

        if (consultorBd == null) {
            throw new ExcepcionNoExiste("El consultor no existe.");
        }

        if (consultor.getClaveUsu() != null && !consultor.getClaveUsu().trim().isEmpty()) {
            consultorBd.setClaveUsu(consultor.getClaveUsu());
        }

        repositorioConsultor.save(consultorBd);
    }

    @Override
    public void eliminar(String nombreUsuario) throws Excepcionbioswork {

        Consultor consultorExiste = repositorioConsultor.findById(nombreUsuario).orElse(null);

        if (consultorExiste == null) {
            throw new ExcepcionNoExiste("El consultor no existe.");
        }

        try {
            repositorioConsultor.deleteById(nombreUsuario);
        } catch (DataIntegrityViolationException e) {
            throw new ExcepcionTieneAsociado("El consultor tiene registros asociados y no puede eliminarse.");
        }
    }
}
