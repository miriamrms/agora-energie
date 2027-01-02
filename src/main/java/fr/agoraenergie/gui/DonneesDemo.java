package fr.agoraenergie.gui;
 
import fr.agoraenergie.exception.OffreInvalideException;
import fr.agoraenergie.marche.MarcheEnergie;
import fr.agoraenergie.marche.Offre;
import fr.agoraenergie.marche.TypeOffre;
import fr.agoraenergie.modele.membre.MembreCommunaute;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import fr.agoraenergie.modele.membre.ProsommateurResidentiel;
/**
 * Données d'exemple pour essayer l'interface.
 * Provisoire : sera remplacée par GestionnaireCommunaute et les vrais membres.
 */
public class DonneesDemo {
 
    private final LocalDateTime instant = LocalDateTime.of(2027, 1, 7, 14, 0);
    /** Membres rangés par nom, dans l'ordre d'ajout. */
    private final Map<String, MembreCommunaute> membres = new LinkedHashMap<>();
    /** Prix fixe provisoire de 0,15 €, en attendant les stratégies de Victor. Réseau de 50 kW. */
    private final MarcheEnergie marche =
            new MarcheEnergie((vente, achat, ratio) -> 0.15, new ZoneReseau(50));
 
    public DonneesDemo() {
        for (String nom : List.of("Maison Leroy", "Maison Diallo", "Résidence Tilleuls",
                "Boulangerie Petit", "Garage Moreau")) {
            // Membre provisoire : à remplacer par ProsommateurResidentiel / ProsommateurProfessionnel
            MembreCommunaute membre = new ProsommateurResidentiel(nom, nom, "brest");            membres.put(nom, membre);
        }
        try {
            remplirMarche();
        } catch (OffreInvalideException e) {
            throw new IllegalStateException("Données d'exemple incorrectes", e);
        }
    }
 
    private void remplirMarche() throws OffreInvalideException {
        // 12:00, un échange réussi
        proposer("Maison Leroy", TypeOffre.VENTE, 4, 0.15);
        proposer("Boulangerie Petit", TypeOffre.ACHAT, 4, 0.17);
        marche.apparier(instant.minusHours(2));
 
        // 13:00, 54 kWh demandés pour un réseau de 50 : échange refusé, puis offres retirées
        Offre tropGrande = proposer("Résidence Tilleuls", TypeOffre.VENTE, 54, 0.14);
        Offre demande = proposer("Boulangerie Petit", TypeOffre.ACHAT, 54, 0.17);
        marche.apparier(instant.minusHours(1));
        marche.retirerOffre(tropGrande);
        marche.retirerOffre(demande);

        // 13:30, l'acheteur n'a pas assez d'argent (40 kWh à 0,90 € = 36 €) : échange annulé
        Offre chere = proposer("Maison Diallo", TypeOffre.VENTE, 40, 0.90);
        Offre sansArgent = proposer("Garage Moreau", TypeOffre.ACHAT, 40, 0.90);
        marche.apparier(instant.minusMinutes(30));
        marche.retirerOffre(chere);
        marche.retirerOffre(sansArgent);
 
        // 14:00, les offres en attente
        proposer("Résidence Tilleuls", TypeOffre.VENTE, 8, 0.14);
        proposer("Maison Leroy", TypeOffre.VENTE, 3, 0.15);
        proposer("Maison Diallo", TypeOffre.VENTE, 2, 0.16);
        proposer("Boulangerie Petit", TypeOffre.ACHAT, 6, 0.17);
        proposer("Garage Moreau", TypeOffre.ACHAT, 4, 0.15);
    }
 
    private Offre proposer(String nom, TypeOffre type, double quantite, double prix)
            throws OffreInvalideException {
        Offre offre = new Offre(getMembre(nom), type, quantite, prix, instant);
        marche.proposerOffre(offre);
        return offre;
    }
 
    /** @return la date de la simulation */
    public LocalDateTime getInstant() {
        return instant;
    }
 
    /** @return le marché affiché */
    public MarcheEnergie getMarche() {
        return marche;
    }
 
    /** @return les noms des membres */
    public List<String> getNomsMembres() {
        return List.copyOf(membres.keySet());
    }
 
    /**
     * @param nom nom d'un membre
     * @return le membre qui porte ce nom
     */
    public MembreCommunaute getMembre(String nom) {
        return membres.get(nom);
    }
 
    /**
     * @param membre membre de la communauté
     * @return son nom
     */
    public String nomDe(MembreCommunaute membre) {
        for (String nom : membres.keySet()) {
            if (membres.get(nom) == membre) {
                return nom;
            }
        }
        return "?";
    }
}
 