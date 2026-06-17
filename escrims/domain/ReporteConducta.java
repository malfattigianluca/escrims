package escrims.domain;

import escrims.typeobject.EstadoReporte;

// Entidad de dominio: reporte de mala conducta entre jugadores
public class ReporteConducta {

    private static long contadorId = 1;

    private Long          id;
    private Scrimmage     scrimmage;
    private Usuario       reportante;
    private Usuario       reportado;
    private EstadoReporte estado;

    public ReporteConducta(Scrimmage scrimmage, Usuario reportante, Usuario reportado) {
        this.id         = contadorId++;
        this.scrimmage  = scrimmage;
        this.reportante = reportante;
        this.reportado  = reportado;
        this.estado     = EstadoReporte.PENDIENTE;
    }

    public void aprobar()  { this.estado = EstadoReporte.APROBADO;  }
    public void rechazar() { this.estado = EstadoReporte.RECHAZADO; }

    public void aplicarSancion(String sancion) {
        if (!estado.permiteSancion()) {
            System.out.println("[REPORTE] No se puede sancionar: el reporte no está aprobado.");
            return;
        }
        System.out.println("[REPORTE] Sanción aplicada a " + reportado.getUsername() + ": " + sancion);
        reportado.getReputacion().registrarStrike();
    }

    public Long          getId()         { return id;         }
    public EstadoReporte getEstado()     { return estado;     }
    public Usuario       getReportante() { return reportante; }
    public Usuario       getReportado()  { return reportado;  }
}
