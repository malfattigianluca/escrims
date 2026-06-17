package escrims.domain;

// Entidad de dominio
public class Region {

    private Long   id;
    private String nombre;
    private String codigo;
    private String servidorPrincipal;

    public Region(Long id, String nombre, String codigo, String servidorPrincipal) {
        this.id               = id;
        this.nombre           = nombre;
        this.codigo           = codigo;
        this.servidorPrincipal = servidorPrincipal;
    }

    public Long   getId()              { return id;               }
    public String getNombre()          { return nombre;           }
    public String obtenerCodigo()      { return codigo;           }
    public String getServidorPrincipal(){ return servidorPrincipal; }

    @Override
    public String toString() { return nombre; }
}
