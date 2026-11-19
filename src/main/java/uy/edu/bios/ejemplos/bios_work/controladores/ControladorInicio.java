package uy.edu.bios.ejemplos.bios_work.controladores;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioArea;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioOfertaTrabajo;

@Controller
@RequestMapping("/")
public class ControladorInicio {

    @Autowired
    private IServicioOfertaTrabajo servicioOfertaTrabajo;

    @Autowired
    private IServicioArea servicioArea;

    @GetMapping
    public String mostrarInicio(@RequestParam(required = false) Integer area, @RequestParam(required = false) String busqueda, Model model) {

        List<OfertaTrabajo> ofertas = servicioOfertaTrabajo.filtrarOfertas(area, busqueda);

        model.addAttribute("ofertas", ofertas);
        model.addAttribute("areas", servicioArea.listar());
        model.addAttribute("area", area);
        model.addAttribute("busqueda", busqueda);

        return "inicio/index";
    }
}