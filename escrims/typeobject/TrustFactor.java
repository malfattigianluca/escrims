package escrims.typeobject;

// Type Object pattern
public class TrustFactor {

    private final int nivel;

    public static final TrustFactor ALTO  = new TrustFactor(3);
    public static final TrustFactor MEDIO = new TrustFactor(2);
    public static final TrustFactor BAJO  = new TrustFactor(1);

    private TrustFactor(int nivel) {
        this.nivel = nivel;
    }

    public boolean permitePostular() {
        return nivel >= 2;
    }

    // ALTO → MEDIO; MEDIO → BAJO; BAJO → BAJO (piso)
    public TrustFactor penalizar() {
        if (this == ALTO)  return MEDIO;
        return BAJO;
    }

    public int getNivel() { return nivel; }

    @Override
    public String toString() {
        if (this == ALTO)  return "ALTO";
        if (this == MEDIO) return "MEDIO";
        return "BAJO";
    }
}
