package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
import uy.edu.bios.ejemplos.bios_work.entidades.Roles;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionNoExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioCliente;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioConsultor;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioPostulacion;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioPostulante;

@Service
public class ServicioPostulante implements IServicioPostulante {

    @Autowired
    private IRepositorioPostulante repositorioPostulante;

    @Autowired
    private IRepositorioCliente repositorioCliente;

    @Autowired
    private IRepositorioConsultor repositorioConsultor;

    @Autowired
    private IRepositorioPostulacion repositorioPostulacion;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Postulante> buscarPorNombreUsu(String nombreUsu) {

        return repositorioPostulante.findByNombreUsuContainingIgnoreCase(nombreUsu);
    }

    @Override
    public Postulante buscar(String nomUsu) {

        return repositorioPostulante.findById(nomUsu).orElse(null);
    }

    @Override
    public void agregar(Postulante postulante) throws Excepcionbioswork {

        boolean existePostulante = repositorioPostulante.existsById(postulante.getNombreUsu());

        boolean existeCliente = repositorioCliente.existsById(postulante.getNombreUsu());

        boolean existeConsultor = repositorioConsultor.existsById(postulante.getNombreUsu());

        if (existePostulante || existeCliente || existeConsultor) {
            throw new ExcepcionExiste("El usuario ya existe");
        }

        Roles rolPostulante = entityManager.getReference(Roles.class, "Postulante");

        postulante.setRol(rolPostulante);
        postulante.setActivo(true);

        repositorioPostulante.save(postulante);
    }

    @Override
    public void modificar(Postulante postulante) throws Excepcionbioswork {

        Postulante postulanteEnBD = repositorioPostulante.findById(postulante.getNombreUsu()).orElse(null);

        if (postulanteEnBD == null) {
            throw new ExcepcionNoExiste("El postulante no existe");
        }

        if (postulante.getClaveUsu() != null && !postulante.getClaveUsu().isEmpty()) {
            postulanteEnBD.setClaveUsu(postulante.getClaveUsu());
        }

        postulanteEnBD.setNombreCompleto(postulante.getNombreCompleto());
        postulanteEnBD.setCedula(postulante.getCedula());
        postulanteEnBD.setFechaNacimiento(postulante.getFechaNacimiento());
        postulanteEnBD.setDepartamentoResidencia(postulante.getDepartamentoResidencia());
        postulanteEnBD.setNombreFoto(postulante.getNombreFoto());
        postulanteEnBD.setNombreCv(postulante.getNombreCv());

        repositorioPostulante.save(postulanteEnBD);
    }

    @Override
    @Transactional
    public void eliminar(String postulante) throws Excepcionbioswork {

        Postulante postulanteExiste = repositorioPostulante.findById(postulante).orElse(null);

        if (postulanteExiste == null) {
            throw new ExcepcionNoExiste("El postulante no existe");
        }

        List<Postulacion> postulaciones = repositorioPostulacion.findByPostulante_NombreUsu(postulante);

        if (!postulaciones.isEmpty()) {
            repositorioPostulacion.deleteByPostulante_NombreUsu(postulante);
        }

        repositorioPostulante.deleteById(postulante);
    }

    @Override
    public List<Postulante> listarTodosConPostulaciones() {

        return repositorioPostulante.findAllPostulantesConPostulaciones();
    }

    @Override
    public List<Postulante> listarPorCliente(String nombreCliente) {

        List<Postulacion> postulaciones = repositorioPostulacion.findByOferta_Cliente_NombreUsu(nombreCliente);

        Map<String, Postulante> postulantesUnicos = new LinkedHashMap<>();

        for (Postulacion postulacion : postulaciones) {
            Postulante postulante = postulacion.getPostulante();

            if (postulante != null) {
                postulantesUnicos.putIfAbsent(postulante.getNombreUsu(), postulante);
            }
        }

        return new ArrayList<>(postulantesUnicos.values());
    }
}
