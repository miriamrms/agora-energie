package fr.agoraenergie.modele.equipement;
import fr.agoraenergie.interfaces.Consommateur;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;

/** Appareil qui consomme de l'energie. */
public abstract class EquipementConsommation extends Equipement implements Consommateur {
    /** l'energuie consomée en une heure par une machine ou appareil */
    private final double consommationNominale;

    protected EquipementConsommation(String id, String nom, double puissanceNominale, ZoneReseau zone, double consommationNominale) {
        super(id, nom, puissanceNominale, zone);
        if (consommationNominale < 0) {
            throw new IllegalArgumentException("consommation invalide");
        }
        this.consommationNominale = consommationNominale;
    }

    /** @return l'energie nécessaire pour une heure*/
    @Override
    public double besoinEnergie() {
        return consommationNominale;
    }

    /** @return l'énergie consommée pendant l'heure, ou 0 si l'appareil est éteint */
    @Override
    public double consommerEnergie(LocalDateTime instant) {
        return estActif() ? besoinEnergie() : 0;
    }
}