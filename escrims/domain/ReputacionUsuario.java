package escrims.domain;

import escrims.typeobject.TrustFactor;

// Entidad de dominio: encapsula el estado reputacional de un usuario
public class ReputacionUsuario {

    private TrustFactor trustFactor;
    private int         strikes;
    private boolean     cooldown;

    public ReputacionUsuario() {
        this.trustFactor = TrustFactor.ALTO;
        this.strikes     = 0;
        this.cooldown    = false;
    }

    public void registrarStrike() {
        strikes++;
        if (strikes >= 3) {
            activarCooldown();
            trustFactor = trustFactor.penalizar();
        }
    }

    public boolean puedePostularse() {
        return !cooldown && trustFactor.permitePostular();
    }

    public void activarCooldown() {
        this.cooldown = true;
    }

    public TrustFactor getTrustFactor() { return trustFactor; }
    public int         getStrikes()     { return strikes;     }
    public boolean     tieneCooldown()  { return cooldown;    }
}
