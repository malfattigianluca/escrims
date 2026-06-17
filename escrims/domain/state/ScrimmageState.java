package escrims.domain.state;

import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;

// Interfaz del patrón State: define las operaciones posibles en cada estado
public interface ScrimmageState {

    void postular(Scrimmage scrimmage, Usuario usuario, Rol rol);
    void confirmar(Scrimmage scrimmage, Usuario usuario);
    void iniciar(Scrimmage scrimmage);
    void finalizar(Scrimmage scrimmage);
    void cancelar(Scrimmage scrimmage);
    String obtenerNombre();
}
