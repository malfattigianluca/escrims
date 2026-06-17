package escrims.service;

import escrims.domain.Scrimmage;
import java.time.LocalDateTime;
import java.util.List;

// Servicio de scheduling: recorre scrimmages y los inicia cuando llega su hora
public class ScrimmageSchedulerService implements IScrimmageSchedulerService {

    private IScrimmageService scrimmageService;

    public ScrimmageSchedulerService(IScrimmageService scrimmageService) {
        this.scrimmageService = scrimmageService;
    }

    @Override
    public boolean debeIniciar(Scrimmage scrimmage) {
        return scrimmage.getFechaHora().isBefore(LocalDateTime.now());
    }

    @Override
    public void iniciarScrimmagesProgramados() {
        System.out.println("[SCHEDULER] Verificando scrimmages programados...");
        List<Scrimmage> todos = scrimmageService.obtenerTodos();
        int iniciados = 0;
        for (Scrimmage scrimmage : todos) {
            if (debeIniciar(scrimmage)) {
                try {
                    scrimmageService.iniciar(scrimmage.getId());
                    iniciados++;
                } catch (Exception e) {
                    System.out.println("[SCHEDULER] No se pudo iniciar scrimmage #"
                                       + scrimmage.getId() + ": " + e.getMessage());
                }
            }
        }
        System.out.println("[SCHEDULER] Scrimmages iniciados automáticamente: " + iniciados);
    }
}
