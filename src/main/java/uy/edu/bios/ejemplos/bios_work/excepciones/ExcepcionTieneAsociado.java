package uy.edu.bios.ejemplos.bios_work.excepciones;

public class ExcepcionTieneAsociado extends Excepcionbioswork {
 
    public ExcepcionTieneAsociado() {
    }
 
    public ExcepcionTieneAsociado(String mensaje) {
        super(mensaje);
    }
 
    public ExcepcionTieneAsociado(String mensaje, Exception excepcionInterna) {
        super(mensaje, excepcionInterna);
    }
 
}
 

