package escrims.notification;

import escrims.domain.AlertaScrimmage;
import escrims.domain.Scrimmage;
import escrims.domain.event.CambioEstadoEvent;
import escrims.domain.event.DomainEvent;
import escrims.domain.event.ScrimmageObserver;
import java.util.ArrayList;
import java.util.List;

// Observer concreto: monitorea nuevos scrimmages y notifica a usuarios con alertas activas
public class AlertaScrimmageObserver implements ScrimmageObserver {

    private List<AlertaScrimmage> alertas;

    public AlertaScrimmageObserver() {
        this.alertas = new ArrayList<AlertaScrimmage>();
    }

    public void registrarAlerta(AlertaScrimmage alerta) {
        alertas.add(alerta);
        System.out.println("[ALERTA] Alerta registrada para "
            + alerta.getUsuario().getUsername()
            + " | Juego: " + alerta.getBusqueda().getJuego().getNombre()
            + " | Region: " + alerta.getBusqueda().getRegion().getNombre());
    }

    public List<AlertaScrimmage> getAlertas() {
        return alertas;
    }

    @Override
    public void actualizar(DomainEvent event) {
        if (!(event instanceof CambioEstadoEvent)) return;
        CambioEstadoEvent cambio = (CambioEstadoEvent) event;
        // Solo nos interesan los eventos de creacion: estadoAnterior vacio → nuevo scrimmage
        if (!cambio.getEstadoAnterior().isEmpty()) return;
        Scrimmage scrimmage = cambio.obtenerScrimmage();
        for (AlertaScrimmage alerta : alertas) {
            if (alerta.debeNotificar(scrimmage)) {
                System.out.println("[ALERTA] ¡Match! → " + alerta.getUsuario().getUsername()
                    + ": Nuevo scrimmage #" + scrimmage.getId()
                    + " | " + scrimmage.getJuego().getNombre()
                    + " " + scrimmage.getFormato().getNombre()
                    + " | " + scrimmage.getRegion().getNombre()
                    + " | Rango: " + scrimmage.getRangoPermitido().getRangoMin().getNombre()
                    + "-" + scrimmage.getRangoPermitido().getRangoMax().getNombre());
            }
        }
    }
}
