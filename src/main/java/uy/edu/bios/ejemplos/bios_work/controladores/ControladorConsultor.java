package uy.edu.bios.ejemplos.bios_work.controladores;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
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
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import uy.edu.bios.ejemplos.bios_work.entidades.Consultor;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioConsultor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

@Controller
@RequestMapping("/consultor")
public class ControladorConsultor {

    @Autowired
    private IServicioConsultor servicioConsultor;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Validator validator;

    @GetMapping("/listar")
    public String listar(@RequestParam(required = false) String criterio, Model model) {

        List<Consultor> consultores = servicioConsultor.buscar(criterio);
        model.addAttribute("consultores", consultores);
        model.addAttribute("criterio", criterio);
        return "consultor/listar-consultores";
    }

    @GetMapping("/agregar")
    public String formularioAgregar(@ModelAttribute Consultor consultor, Model model) {

        model.addAttribute("consultor", new Consultor());
        model.addAttribute("accion", "/consultor/agregar");
        return "consultor/agregar-consultor";
    }

    
    @PostMapping("/agregar")
    public String procesarAgregar(@ModelAttribute Consultor consultor, BindingResult result, Model model, RedirectAttributes attributes) {

        for (ConstraintViolation<Consultor> error : validator.validate(consultor)) {
            String campo = error.getPropertyPath().toString();

            if (!campo.equals("rol")) {
                result.rejectValue(campo, "validacion", error.getMessage());
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("accion", "/consultor/agregar");
            model.addAttribute("deshabilitarClave", false);
            return "consultor/agregar-consultor";
        }

        if (consultor.getRepclaveUsu() == null || !consultor.getRepclaveUsu().equals(consultor.getClaveUsu())) {
            result.rejectValue("repclaveUsu", "error.consultor", "Las contraseñas no coinciden.");
            model.addAttribute("accion", "/consultor/agregar");
            model.addAttribute("deshabilitarClave", false);
            return "consultor/agregar-consultor";
        }

        try {
            consultor.setClaveUsu(passwordEncoder.encode(consultor.getClaveUsu()));
            servicioConsultor.agregar(consultor);
            attributes.addFlashAttribute("mensaje", "Consultor agregado con éxito.");
            return "redirect:/consultor/listar";
        } catch (Exception e) {
            model.addAttribute("mensaje", "¡ERROR! " + e.getMessage());
            model.addAttribute("accion", "/consultor/agregar");
            model.addAttribute("deshabilitarClave", false);
            return "consultor/agregar-consultor";
        }
    }


    @GetMapping("/modificar/{nombreUsuario}")
    public String formularioModificar(@PathVariable String nombreUsuario, Model model, RedirectAttributes attributes) {

        Consultor consultor = servicioConsultor.obtener(nombreUsuario);

        if (consultor == null) {
            attributes.addFlashAttribute("mensaje", "Consultor no encontrado.");
            return "redirect:/consultor/listar";
        }

        model.addAttribute("consultor", consultor);
        model.addAttribute("accion", "/consultor/modificar");
        model.addAttribute("deshabilitarClave", true);
        model.addAttribute("contrasenaFalsa", UUID.randomUUID().toString());
        return "consultor/modificar-consultor";
    }
    
    @PostMapping("/modificar")
    public String procesarModificar(@ModelAttribute Consultor consultor, BindingResult result, Model model, @RequestParam("contrasenaFalsa") String contrasenaFalsa, @RequestParam("nuevaClaveUsu") String nuevaClaveUsu, RedirectAttributes attributes) {

        for (ConstraintViolation<Consultor> error : validator.validate(consultor)) {
            String campo = error.getPropertyPath().toString();

            if (!campo.equals("rol")) {
                result.rejectValue(campo, "validacion", error.getMessage());
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("accion", "/consultor/modificar");
            model.addAttribute("deshabilitarClave", true);
            model.addAttribute("contrasenaFalsa", contrasenaFalsa);
            return "consultor/modificar-consultor";
        }

        boolean ingresarNuevaClave = nuevaClaveUsu != null && !nuevaClaveUsu.isBlank();
        boolean ingresarRepeticion = consultor.getRepclaveUsu() != null && !consultor.getRepclaveUsu().isBlank();

        if (!ingresarNuevaClave && ingresarRepeticion) {
            result.rejectValue("claveUsu", "error.consultor", "Debe ingresar la nueva contraseña.");
        } else if (ingresarNuevaClave && !nuevaClaveUsu.equals(consultor.getRepclaveUsu())) {
            result.rejectValue("repclaveUsu", "error.consultor", "Las contraseñas no coinciden.");
        }

        if (result.hasErrors()) {
            model.addAttribute("accion", "/consultor/modificar");
            model.addAttribute("deshabilitarClave", true);
            model.addAttribute("contrasenaFalsa", contrasenaFalsa);
            return "consultor/modificar-consultor";
        }

        try {
            Consultor consultorEnBD = servicioConsultor.obtener(consultor.getNombreUsu());

            if (consultorEnBD == null) {
                throw new Exception("Consultor no encontrado.");
            }

            if (ingresarNuevaClave) {
                consultorEnBD.setClaveUsu(passwordEncoder.encode(nuevaClaveUsu));
            }

            servicioConsultor.modificar(consultorEnBD);

            attributes.addFlashAttribute("mensaje", "Consultor modificado con éxito.");
            return "redirect:/consultor/listar";

        } catch (Exception e) {
            model.addAttribute("mensaje", "Error al modificar: " + e.getMessage());
            model.addAttribute("accion", "/consultor/modificar");
            model.addAttribute("deshabilitarClave", true);
            model.addAttribute("contrasenaFalsa", contrasenaFalsa);
            return "consultor/modificar-consultor";
        }
    }

    @GetMapping("/eliminar/{nombreUsuario}")
    public String mostrarEliminar(@PathVariable String nombreUsuario, Model model) {

        Consultor consultor = servicioConsultor.obtener(nombreUsuario);

        if (consultor != null) {
            model.addAttribute("consultor", consultor);
        } else {
            model.addAttribute("mensaje", "No se encontró el consultor " + nombreUsuario + ".");
        }

        return "consultor/eliminar-consultor";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("nombreUsu") String nombreUsu, HttpServletRequest request, HttpServletResponse response, RedirectAttributes attributes, Model model) {

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            boolean eliminarCuentaPropia = authentication != null && !(authentication instanceof AnonymousAuthenticationToken) && authentication.getName().equals(nombreUsu);
            servicioConsultor.eliminar(nombreUsu);

            if (eliminarCuentaPropia) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
                attributes.addFlashAttribute("mensaje", "Tu cuenta ha sido eliminada exitosamente.");
                return "redirect:/";
            }

            attributes.addFlashAttribute("mensaje", "Consultor eliminado con éxito.");
            return "redirect:/consultor/listar";

        } catch (Exception e) {
            model.addAttribute("mensaje", "Ocurrió un inconveniente, vuelva a intentar. " + e.getMessage());
            model.addAttribute("consultor", servicioConsultor.obtener(nombreUsu));
            return "consultor/eliminar-consultor";
        }
    }

    @GetMapping("/{nombreUsuario}")
    public String mostrarDetalle(@PathVariable("nombreUsuario") String nombreUsuario, Model model) {

        Consultor consultor = servicioConsultor.obtener(nombreUsuario);

        if (consultor != null) {
            model.addAttribute("consultor", consultor);
        } else {
            model.addAttribute("mensaje", "¡ERROR! No se encontró el consultor con el nombre de usuario " + nombreUsuario + ".");
        }

        return "consultor/detalle-consultor";
    }
}