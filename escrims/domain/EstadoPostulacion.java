package escrims.domain;

// Interfaz mini-State para el ciclo de vida de una Postulacion
public interface EstadoPostulacion {

    void aceptar(Postulacion postulacion);
    void rechazar(Postulacion postulacion, String motivo);
    boolean estaPendiente();
    boolean estaAceptada();
    boolean estaRechazada();
}
