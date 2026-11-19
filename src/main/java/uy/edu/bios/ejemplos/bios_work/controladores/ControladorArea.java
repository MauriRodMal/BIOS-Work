package uy.edu.bios.ejemplos.bios_work.controladores;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import uy.edu.bios.ejemplos.bios_work.entidades.Area;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioArea;

@Controller
@RequestMapping("/area")
public class ControladorArea {

    @Autowired
    private IServicioArea servicioArea;

    @GetMapping("/listar")
    public String listar(Model model) {

        List<Area> areas = servicioArea.listar();
        model.addAttribute("areas", areas);
        model.addAttribute("busquedaRealizada", false);

        return "area/listar-areas";
    }

    @GetMapping("/buscar")
    public String buscarcodigo(@RequestParam(required = false) Integer codigoArea, Model model) {

        model.addAttribute("codigoArea", codigoArea);
        model.addAttribute("busquedaRealizada", true);

        if (codigoArea == null) {
            model.addAttribute("mensaje", "Por favor ingrese un código de área para buscar.");
            model.addAttribute("areas", new ArrayList<Area>());
            return "area/listar-areas";
        }

        Area area = servicioArea.buscarArea(codigoArea);

        if (area == null) {
            model.addAttribute("mensaje", "No se encontró el área: " + codigoArea);
            model.addAttribute("areas", new ArrayList<Area>());
            return "area/listar-areas";
        }

        List<Area> areafilt = new ArrayList<>();
        areafilt.add(area);
        model.addAttribute("areas", areafilt);

        return "area/listar-areas";
    }

    @GetMapping("/agregar")
    public String formularioAgregar(@ModelAttribute Area area, Model model) {

        model.addAttribute("area", area);
        model.addAttribute("accion", "/area/agregar");
        model.addAttribute("deshabilitarClave", false);

        return "area/agregar-area";
    }

    @PostMapping("/agregar")
    public String procesarAgregar(@ModelAttribute @Valid Area area, BindingResult result, Model model, RedirectAttributes attributes) {

        model.addAttribute("area", area);
        model.addAttribute("accion", "/area/agregar");
        model.addAttribute("deshabilitarClave", false);

        if (result.hasErrors()) {
            return "area/agregar-area";
        }

        try {
            servicioArea.agregar(area);
            attributes.addFlashAttribute("mensaje", "Área agregada con éxito.");
            return "redirect:/area/listar";

        } catch (Excepcionbioswork e) {
            model.addAttribute("mensaje", e.getMessage());
            return "area/agregar-area";
        }
    }

    @GetMapping("/modificar/{codigoArea}")
    public String modificar(@PathVariable Integer codigoArea, Model modelo) {

        Area area = servicioArea.buscarArea(codigoArea);

        if (area == null) {
            return "redirect:/area/listar";
        }

        modelo.addAttribute("area", area);
        modelo.addAttribute("accion", "/area/modificar");
        modelo.addAttribute("deshabilitarClave", true);

        return "area/modificar-area";
    }

    @PostMapping("/modificar")
    public String Modificar(@ModelAttribute @Valid Area area, BindingResult result, Model model, RedirectAttributes attributes) {

        model.addAttribute("area", area);
        model.addAttribute("accion", "/area/modificar");
        model.addAttribute("deshabilitarClave", true);

        if (result.hasErrors()) {
            return "area/modificar-area";
        }

        try {
            servicioArea.modificar(area);
            attributes.addFlashAttribute("mensaje", "Área modificada con éxito.");
            return "redirect:/area/listar";

        } catch (Excepcionbioswork e) {
            model.addAttribute("mensaje", e.getMessage());
            return "area/modificar-area";
        }
    }

    @GetMapping("/eliminar/{codigoArea}")
    public String mostrarEliminar(@PathVariable Integer codigoArea, Model model) {

        Area area = servicioArea.buscarArea(codigoArea);

        if (area != null) {
            model.addAttribute("area", area);
        } else {
            model.addAttribute("mensaje", "No se encontró el área con el código " + codigoArea + ".");
        }

        return "area/eliminar-area";
    }

    @PostMapping("/eliminar")
    public String Eliminar(@RequestParam Integer codigoArea, Model model, RedirectAttributes attributes) {

        try {
            servicioArea.eliminar(codigoArea);
            attributes.addFlashAttribute("mensaje", "Área eliminada con éxito.");
            return "redirect:/area/listar";

        } catch (Excepcionbioswork e) {
            model.addAttribute("mensaje", e.getMessage());
            model.addAttribute("area", servicioArea.buscarArea(codigoArea));
            return "area/eliminar-area";
        }
    }
}
