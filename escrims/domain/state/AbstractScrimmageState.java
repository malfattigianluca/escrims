package escrims.domain.state;

import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;

// Clase abstracta del patrón State: bloquea por defecto todas las operaciones
public abstract class AbstractScrimmageState implements ScrimmageState {

    @Override
    public void postular(Scrimmage scrimmage, Usuario usuario, Rol rol) {
        throw new UnsupportedOperationException(
            "Operación no permitida en estado: " + obtenerNombre());
    }

    @Override
    public void confirmar(Scrimmage scrimmage, Usuario usuario) {
        throw new UnsupportedOperationException(
            "Operación no permitida en estado: " + obtenerNombre());
    }

    @Override
    public void iniciar(Scrimmage scrimmage) {
        throw new UnsupportedOperationException(
            "Operación no permitida en estado: " + obtenerNombre());
    }

    @Override
    public void finalizar(Scrimmage scrimmage) {
        throw new UnsupportedOperationException(
            "Operación no permitida en estado: " + obtenerNombre());
    }

    @Override
    public void cancelar(Scrimmage scrimmage) {
        throw new UnsupportedOperationException(
            "Operación no permitida en estado: " + obtenerNombre());
    }

    @Override
    public abstract String obtenerNombre();
}
