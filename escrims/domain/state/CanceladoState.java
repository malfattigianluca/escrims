package escrims.domain.state;

// Estado concreto del patrón State: scrimmage cancelado, ninguna operación es válida
public class CanceladoState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "Cancelado"; }
}
