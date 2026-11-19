package uy.edu.bios.ejemplos.bios_work;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarClave {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println(encoder.encode("BiosWork123"));
    }
}