package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import uy.edu.bios.ejemplos.bios_work.entidades.Area;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionNoExiste;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionTieneAsociado;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioArea;

@Service    
public class ServicioArea implements IServicioArea{

    private final IRepositorioArea repositorioArea;

    public ServicioArea(IRepositorioArea repositorio) {

        repositorioArea=repositorio;        
    }

    @Override
    public List<Area> listar() {

        return repositorioArea.findAll();
    }

    @Override
    public Area buscarArea(Integer codigoArea) {

        return repositorioArea.findById(codigoArea).orElse(null);
    }

    @Override
    public void agregar(Area area) throws Excepcionbioswork {

        Area areaExiste = repositorioArea.findById(area.getCodigoArea()).orElse(null);
        
        if(areaExiste != null) {
            throw new ExcepcionExiste ("El código " + area.getCodigoArea() + " ya está utilizado por otra área.");
        }

        repositorioArea.save(area);
    }

    @Override
    public void modificar(Area area) throws Excepcionbioswork {

        Area areaExiste = repositorioArea.findById(area.getCodigoArea()).orElse(null);
        
        if(areaExiste == null)
        {
            throw new ExcepcionNoExiste("El area no existe");
        }

        repositorioArea.save(area);
    }

    @Override
    public void eliminar(Integer codigoArea) throws Excepcionbioswork {

        Area areaExiste = repositorioArea.findById(codigoArea).orElse(null);

        if (areaExiste == null) {
            throw new ExcepcionNoExiste("El area no existe");
        }

        try {
            repositorioArea.deleteById(codigoArea);
        } catch (DataIntegrityViolationException e) {
            throw new ExcepcionTieneAsociado("El area esta asociada a una oferta.");
        }
    }
    
}
