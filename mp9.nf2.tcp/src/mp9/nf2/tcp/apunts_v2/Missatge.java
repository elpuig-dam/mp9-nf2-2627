package mp9.nf2.tcp.apunts_v2;

import java.io.Serializable;

public class Missatge implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom;
    private String missatge;

    public Missatge(String nom, String missatge) {
        this.nom = nom;
        this.missatge = missatge;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getMissatge() {
        return missatge;
    }

    public void setMissatge(String missatge) {
        this.missatge = missatge;
    }

    @Override
    public String toString() {
        return nom + "$: " + missatge;
    }
}
