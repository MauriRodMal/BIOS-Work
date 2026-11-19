package uy.edu.bios.ejemplos.bios_work.controladores;
import java.security.Principal;
import java.time.LocalDate;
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
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioArea;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioCliente;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioOfertaTrabajo;

@Controller
@RequestMapping("/ofertatrabajo")
public class ControladorOfertaTrabajo {

    @Autowired
    private IServicioOfertaTrabajo servicioOfertaTrabajo;

    @Autowired
    private IServicioArea servicioArea;

    @Autowired
    private IServicioCliente servicioCliente;

    @GetMapping("/listar")
    public String listarofertasxcliente(Principal principal, Model model) {

        String nombreCliente = principal.getName();
        List<OfertaTrabajo> ofertas = servicioOfertaTrabajo.listarPorCliente(nombreCliente);
        model.addAttribute("ofertatrabajo", ofertas);
        return "ofertatrabajo/listar-ofertas-cliente";
    }

    @GetMapping("/buscar")
    public String buscarCodigo(@RequestParam Integer codigo, Principal principal, Model model) {

        OfertaTrabajo oferta = servicioOfertaTrabajo.obtener(codigo);

        if (perteneceAlCliente(oferta, principal)) {
            List<OfertaTrabajo> ofertasFiltradas = new ArrayList<>();
            ofertasFiltradas.add(oferta);
            model.addAttribute("ofertatrabajo", ofertasFiltradas);
        } else {
            model.addAttribute("mensaje", "No se encontró una oferta disponible con el código: " + codigo + ".");
            model.addAttribute("ofertatrabajo", new ArrayList<OfertaTrabajo>());
        }

        return "ofertatrabajo/listar-ofertas-cliente";
    }

    @GetMapping("/agregar")
    public String agregarOfertaTrabajoGet(@ModelAttribute OfertaTrabajo ofertatrabajo, Model model) {

        ofertatrabajo.setActivo(true);

        model.addAttribute("ofertatrabajo", ofertatrabajo);
        model.addAttribute("areas", servicioArea.listar());
        return "ofertatrabajo/agregar-oferta";
    }

    @PostMapping("/agregar")
    public String agregarOfertaTrabajoPost(@ModelAttribute("ofertatrabajo") @Valid OfertaTrabajo ofertatrabajo, BindingResult resultado, Model model, RedirectAttributes attributes, Principal principal) {

        model.addAttribute("areas", servicioArea.listar());

        if (resultado.hasErrors()) {
            return "ofertatrabajo/agregar-oferta";
        }

        try {

            if (ofertatrabajo.getArea() != null && ofertatrabajo.getArea().getCodigoArea() != null) {
                ofertatrabajo.setArea(servicioArea.buscarArea(ofertatrabajo.getArea().getCodigoArea()));
            }

            ofertatrabajo.setCliente(servicioCliente.obtener(principal.getName()));

            if (ofertatrabajo.getArea() == null || ofertatrabajo.getCliente() == null) {
                model.addAttribute("mensaje", "Error! - No se pudo asociar el área o el cliente autenticado.");
                return "ofertatrabajo/agregar-oferta";
            }

            servicioOfertaTrabajo.agregar(ofertatrabajo);
            attributes.addFlashAttribute("mensaje", "La oferta de trabajo fue agregada correctamente.");
            return "redirect:/ofertatrabajo/listar";

        } catch (Exception e) {
            model.addAttribute("mensaje", "Error! - " + e.getMessage());
            return "ofertatrabajo/agregar-oferta";
        }
    }

    @GetMapping("/modificar")
    public String modificarOfertaTrabajoGet(@RequestParam Integer id, Principal principal, Model model, RedirectAttributes attributes) {

        OfertaTrabajo ofertaTrabajo = servicioOfertaTrabajo.obtener(id);

        if (!perteneceAlCliente(ofertaTrabajo, principal)) {
            attributes.addFlashAttribute("mensaje", "No existe una oferta disponible con el id: " + id + ".");
            return "redirect:/ofertatrabajo/listar";
        }

        model.addAttribute("areas", servicioArea.listar());
        model.addAttribute("ofertatrabajo", ofertaTrabajo);
        return "ofertatrabajo/modificar-oferta";
    }

    @PostMapping("/modificar")
    public String modificarOfertaTrabajoPost(@ModelAttribute("ofertatrabajo") @Valid OfertaTrabajo ofertaTrabajo, BindingResult resultado, Model model, RedirectAttributes attributes, Principal principal) {

        if (ofertaTrabajo.getCodigo() == null) {
            attributes.addFlashAttribute("mensaje", "No se recibió un código de oferta válido.");
            return "redirect:/ofertatrabajo/listar";
        }

        OfertaTrabajo ofertaEnBD = servicioOfertaTrabajo.obtener(ofertaTrabajo.getCodigo());

        if (!perteneceAlCliente(ofertaEnBD, principal)) {
            attributes.addFlashAttribute("mensaje", "No existe una oferta disponible para modificar.");
            return "redirect:/ofertatrabajo/listar";
        }

        model.addAttribute("areas", servicioArea.listar());

        if (resultado.hasErrors()) {
            model.addAttribute("ofertatrabajo", ofertaTrabajo);
            return "ofertatrabajo/modificar-oferta";
        }

        try {

            if (ofertaTrabajo.getArea() != null && ofertaTrabajo.getArea().getCodigoArea() != null) {
                ofertaEnBD.setArea(servicioArea.buscarArea(ofertaTrabajo.getArea().getCodigoArea()));
            }

            ofertaEnBD.setFechaCierre(ofertaTrabajo.getFechaCierre());
            ofertaEnBD.setTitulo(ofertaTrabajo.getTitulo());
            ofertaEnBD.setDescDetallada(ofertaTrabajo.getDescDetallada());
            ofertaEnBD.setPuestoVacante(ofertaTrabajo.getPuestoVacante());
            ofertaEnBD.setActivo(ofertaTrabajo.isActivo());

            servicioOfertaTrabajo.modificar(ofertaEnBD);
            attributes.addFlashAttribute("mensaje", "La oferta de trabajo fue modificada correctamente.");
            return "redirect:/ofertatrabajo/listar";

        } catch (Exception e) {
            model.addAttribute("ofertatrabajo", ofertaTrabajo);
            model.addAttribute("mensaje", "Error! - " + e.getMessage());
            return "ofertatrabajo/modificar-oferta";
        }
    }

    @PostMapping("/eliminar")
    public String eliminarOfertaTrabajoPost(@RequestParam Integer codigo, Principal principal, Model model, RedirectAttributes attributes) {

        OfertaTrabajo ofertaTrabajo = servicioOfertaTrabajo.obtener(codigo);

        if (!perteneceAlCliente(ofertaTrabajo, principal)) {
            attributes.addFlashAttribute("mensaje", "No existe una oferta disponible para eliminar.");
            return "redirect:/ofertatrabajo/listar";
        }

        try {
            servicioOfertaTrabajo.eliminar(codigo);
            attributes.addFlashAttribute("mensaje", "La oferta de trabajo fue eliminada correctamente.");
            return "redirect:/ofertatrabajo/listar";

        } catch (Exception e) {
            model.addAttribute("ofertatrabajo", ofertaTrabajo);
            model.addAttribute("mensaje", "Error! - " + e.getMessage());
            return "ofertatrabajo/eliminar-oferta";
        }
    }

    @GetMapping("/{id}")
    public String datosOfertaTrabajo(@PathVariable("id") Integer id, Principal principal, Model model) {

        OfertaTrabajo ofertaTrabajo = servicioOfertaTrabajo.obtener(id);

        if (ofertaTrabajo == null) {
            model.addAttribute("mensaje", "No existe una oferta de trabajo con el id: " + id + ".");
        } else if (principal != null && perteneceAlCliente(ofertaTrabajo, principal)) {
            model.addAttribute("ofertatrabajo", ofertaTrabajo);
        } else if (!ofertaTrabajo.isActivo() || !ofertaTrabajo.getFechaCierre().isAfter(LocalDate.now())) {
            model.addAttribute("mensaje", "No existe una oferta de trabajo vigente con el id: " + id + ".");
        } else {
            model.addAttribute("ofertatrabajo", ofertaTrabajo);
        }

        return "ofertatrabajo/detalle-oferta";
    }

    @GetMapping("/confirmaEliminar/{id}")
    public String eliminarOfertaTrabajoGet(@PathVariable Integer id, Principal principal, Model model, RedirectAttributes attributes) {

        OfertaTrabajo ofertaTrabajo = servicioOfertaTrabajo.obtener(id);

        if (!perteneceAlCliente(ofertaTrabajo, principal)) {
            attributes.addFlashAttribute("mensaje", "No existe una oferta disponible para eliminar.");
            return "redirect:/ofertatrabajo/listar";
        }

        model.addAttribute("ofertatrabajo", ofertaTrabajo);
        return "ofertatrabajo/eliminar-oferta";
    }

    private boolean perteneceAlCliente(OfertaTrabajo oferta, Principal principal) {
        return oferta != null && oferta.getCliente() != null && oferta.getCliente().getNombreUsu().equals(principal.getName());
    }
}