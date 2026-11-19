package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioPostulacion;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioPostulante;

@Service
public class ServicioPostulacion implements IServicioPostulacion {

    @Autowired
    private IRepositorioPostulacion repositorioPostulacion;

    @Autowired
    private IRepositorioPostulante repositorioPostulante;

    @Override
    public List<Postulante> listarPorCliente(String nombreCliente) {
        return repositorioPostulacion.findPostulantesPorCliente(nombreCliente);
    }

    @Override
    public List<Postulante> listarTodos() {
        return repositorioPostulante.findAll();
    }

    @Override
    public List<Integer> obtenerIdsOfertasPostuladas(Postulante postulante) {
        return repositorioPostulacion.obtenerIdsOfertasPostuladas(postulante);
    }

    @Override
    public List<Postulacion> listarPorPostulante(Postulante postulante) {
        return repositorioPostulacion.findByPostulante(postulante);
    }

    @Override
    public List<Postulacion> listarPorOferta(OfertaTrabajo oferta) {
        return repositorioPostulacion.findByOferta(oferta);
    }

    @Override
    public Postulacion buscarPorId(Integer idPostulacion) {
        return repositorioPostulacion.findById(idPostulacion).orElse(null);
    }

    @Override
    public void agregar(Postulacion postulacion) {
        repositorioPostulacion.save(postulacion);
    }

    @Override
    public void eliminar(Integer idPostulacion) {
        repositorioPostulacion.deleteById(idPostulacion);
    }

    @Override
    public boolean existe(Postulante postulante, OfertaTrabajo oferta) {
        return repositorioPostulacion.findByOfertaAndPostulante(oferta, postulante).isPresent();
    }
}