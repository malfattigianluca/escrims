package escrims.domain;

import escrims.typeobject.CanalNotificacion;
import escrims.typeobject.EstadoNotificacion;
import escrims.typeobject.TipoNotificacion;

// Entidad de dominio: mensaje enviado a un usuario por un canal determinado
public class Notificacion {

    private static long contadorId = 1;

    private Long               id;
    private Usuario            destinatario;
    private TipoNotificacion   tipo;
    private CanalNotificacion  canal;
    private EstadoNotificacion estado;
    private String             mensaje;

    public Notificacion(Usuario destinatario, TipoNotificacion tipo,
                        CanalNotificacion canal, String mensaje) {
        this.id           = contadorId++;
        this.destinatario = destinatario;
        this.tipo         = tipo;
        this.canal        = canal;
        this.mensaje      = mensaje;
        this.estado       = EstadoNotificacion.PENDIENTE;
    }

    public void marcarComoEnviada() { this.estado = EstadoNotificacion.ENVIADA; }
    public void marcarComoFallida() { this.estado = EstadoNotificacion.FALLIDA; }

    public Long              getId()           { return id;           }
    public Usuario           getDestinatario() { return destinatario; }
    public CanalNotificacion getCanal()        { return canal;        }
    public TipoNotificacion  getTipo()         { return tipo;         }
    public String            getMensaje()      { return mensaje;      }
    public EstadoNotificacion getEstado()      { return estado;       }
}
