package fr.agoraenergie.modele.equipement;
import fr.agoraenergie.interfaces.Pilotable;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;

/** appareil qui peut programmer sa consommation selon l'heure et le prix. */
public class ApplianceProgrammable extends EquipementConsommation implements Pilotable {

    /** Prix maximal accepté par l'utilisateur */
    private final double prixSeuil;
    /** heure de demarrage prévue, ou null si aucune. */
    private LocalDateTime heureProgrammee;

    public ApplianceProgrammable(String id, String nom, double puissanceNominale, ZoneReseau zone, double consommationNominale, double prixSeuil) {
        super(id, nom, puissanceNominale, zone, consommationNominale);
        this.prixSeuil = prixSeuil;
    }

    /** Met l'appareil en marche. */
    @Override
    public void activer() {
        setActif(true);
    }

    /** Arrête l'appareil. */
    @Override
    public void desactiver() {
        setActif(false);
    }

    /** @param instant nouvelle heure de démarrage */
    @Override
    public void reprogrammer(LocalDateTime instant) {
        heureProgrammee = instant;
    }

    /** @param prix prix actuel : trop cher, l'appareil s'arrête ; sinon, il démarre */
    public void decalerSelonPrix(double prix) {
        if (prix > prixSeuil) {
            desactiver();
        } else {
            activer();
        }
    }

    /** @return l'énergie consommée, ou 0 avant l'heure programmée */
    @Override
    public double consommerEnergie(LocalDateTime instant) {
        if (heureProgrammee != null && instant.isBefore(heureProgrammee)) {
            return 0;
        }
        return super.consommerEnergie(instant);
    }
}