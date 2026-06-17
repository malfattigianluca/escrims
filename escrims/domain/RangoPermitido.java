package escrims.domain;

// Value Object: define el intervalo de rangos permitidos en un scrimmage
public class RangoPermitido {

    private Rango rangoMin;
    private Rango rangoMax;

    public RangoPermitido(Rango rangoMin, Rango rangoMax) {
        this.rangoMin = rangoMin;
        this.rangoMax = rangoMax;
    }

    // Delega la verificación en el propio Rango
    public boolean contiene(Rango rango) {
        return rango.estaDentroDelRango(rangoMin, rangoMax);
    }

    public Rango getRangoMin() { return rangoMin; }
    public Rango getRangoMax() { return rangoMax; }
}
