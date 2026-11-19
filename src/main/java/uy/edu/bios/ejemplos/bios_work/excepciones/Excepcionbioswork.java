package uy.edu.bios.ejemplos.bios_work.excepciones;

public class Excepcionbioswork extends Exception {

    public Excepcionbioswork() {
    }

    public Excepcionbioswork(String mensaje) {
        super(mensaje);
    }

    public Excepcionbioswork(String mensaje, Exception excepcionInterna) {
        super(mensaje, excepcionInterna);
    }
}