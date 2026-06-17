package escrims.domain;

// Estado concreto del patrón State para Postulacion
public class PostulacionRechazada implements EstadoPostulacion {

    @Override
    public void aceptar(Postulacion postulacion) {
        throw new UnsupportedOperationException("Ya fue rechazada");
    }

    @Override
    public void rechazar(Postulacion postulacion, String motivo) {
        throw new UnsupportedOperationException("Ya fue rechazada");
    }

    @Override public boolean estaPendiente()  { return false; }
    @Override public boolean estaAceptada()   { return false; }
    @Override public boolean estaRechazada()  { return true;  }
}
