package escrims.domain;

// Estado concreto del patrón State para Postulacion
public class PostulacionAceptada implements EstadoPostulacion {

    @Override
    public void aceptar(Postulacion postulacion) {
        throw new UnsupportedOperationException("Ya fue aceptada");
    }

    @Override
    public void rechazar(Postulacion postulacion, String motivo) {
        throw new UnsupportedOperationException("Ya fue aceptada");
    }

    @Override public boolean estaPendiente()  { return false; }
    @Override public boolean estaAceptada()   { return true;  }
    @Override public boolean estaRechazada()  { return false; }
}
