package escrims.service;

import escrims.domain.Scrimmage;

// Interfaz del servicio de scheduling: inicia scrimmages cuando llega su hora
public interface IScrimmageSchedulerService {

    void    iniciarScrimmagesProgramados();
    boolean debeIniciar(Scrimmage scrimmage);
}
