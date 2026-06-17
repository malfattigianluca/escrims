package escrims.domain;

// Estado concreto del patrón State para Postulacion
public class PostulacionPendiente implements EstadoPostulacion {

    @Override
    public void aceptar(Postulacion postulacion) {
        postulacion.cambiarEstado(new PostulacionAceptada());
    }

    @Override
    public void rechazar(Postulacion postulacion, String motivo) {
        postulacion.cambiarEstado(new PostulacionRechazada());
    }

    @Override public boolean estaPendiente()  { return true;  }
    @Override public boolean estaAceptada()   { return false; }
    @Override public boolean estaRechazada()  { return false; }
}
