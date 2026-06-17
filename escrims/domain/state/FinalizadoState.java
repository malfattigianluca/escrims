package escrims.domain.state;

// Estado concreto del patrón State: scrimmage terminado, ninguna operación es válida
public class FinalizadoState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "Finalizado"; }
}
