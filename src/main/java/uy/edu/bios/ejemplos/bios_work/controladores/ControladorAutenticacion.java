package uy.edu.bios.ejemplos.bios_work.controladores;
import java.security.Principal;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ControladorAutenticacion {

    @GetMapping("/login")
    public String ingresar(Principal principal, @RequestParam(value = "error", required = false) String error, Model model) {

        if (principal != null && !(principal instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        if (error != null) {
            model.addAttribute("error", "El usuario o la contraseña son incorrectos.");
        }

        return "seguridad/iniciar-sesion";
    }
}