package uy.edu.bios.ejemplos.bios_work.excepciones;

public class ExcepcionNoExiste extends Excepcionbioswork {

    public ExcepcionNoExiste() {
    }

    public ExcepcionNoExiste(String mensaje) {
        super(mensaje);
    }

    public ExcepcionNoExiste(String mensaje, Exception excepcionInterna) {
        super(mensaje, excepcionInterna);
    }
}