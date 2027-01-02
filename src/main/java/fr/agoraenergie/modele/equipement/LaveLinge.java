package fr.agoraenergie.modele.equipement;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;

/** Lave linge : le programme ECO consomme moins */
public class LaveLinge extends ApplianceProgrammable {

    /** Part de l'énergie utilisée par le programme ECO. */
    private static final double FACTEUR_ECO = 0.6;
    /** Programme choisi, ECO ou NORMAL. */
    private final String programme;

    public LaveLinge(String id, String nom, double puissanceNominale, ZoneReseau zone, double consommationNominale, double prixSeuil, String programme) {
        super(id, nom, puissanceNominale, zone, consommationNominale, prixSeuil);
        this.programme = programme;
    }

    /** @return l'energie consomee selon le programme, en kWh */
    @Override
    public double consommerEnergie(LocalDateTime instant) {
        double energie = super.consommerEnergie(instant);
        return "ECO".equals(programme) ? energie * FACTEUR_ECO : energie;
    }
}
