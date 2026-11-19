package uy.edu.bios.ejemplos.bios_work.excepciones;

public class ExcepcionExiste extends Excepcionbioswork {

    public ExcepcionExiste() {

    }

    public ExcepcionExiste(String mensaje) {
        super(mensaje);
    }

    public ExcepcionExiste(String mensaje, Exception excepcionInterna) {
        super(mensaje, excepcionInterna);
    }
}