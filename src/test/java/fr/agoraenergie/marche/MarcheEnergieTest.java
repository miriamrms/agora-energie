package fr.agoraenergie.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.agoraenergie.exception.OffreInvalideException;
import fr.agoraenergie.modele.membre.MembreCommunaute;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import fr.agoraenergie.modele.membre.ProsommateurResidentiel;
class MarcheEnergieTest {

    private final LocalDateTime date = LocalDateTime.of(2027, 1, 1, 12, 0);
    private final MarcheEnergie marche =
            new MarcheEnergie((vente, achat, ratio) -> 0.20, new ZoneReseau(100));
    private final MembreCommunaute vendeur = new ProsommateurResidentiel("1", "Test", "brest");
    private final MembreCommunaute acheteur = new ProsommateurResidentiel("1", "Test", "brest");

    @BeforeEach
    void donnerDeLArgentALAcheteur() {
        acheteur.crediter(100);
    }

    private Offre vente(double quantite, double prix) {
        return new Offre(vendeur, TypeOffre.VENTE, quantite, prix, date);
    }

    private Offre achat(double quantite, double prix) {
        return new Offre(acheteur, TypeOffre.ACHAT, quantite, prix, date);
    }

    // --- proposerOffre ---

    @Test
    void refuseUneOffreIncomplete() {
        assertThrows(OffreInvalideException.class, () -> marche.proposerOffre(null));
        assertThrows(OffreInvalideException.class, () -> marche.proposerOffre(
                new Offre(null, TypeOffre.VENTE, 5, 0.15, date)));
        assertThrows(OffreInvalideException.class, () -> marche.proposerOffre(
                new Offre(vendeur, null, 5, 0.15, date)));
    }

    @Test
    void refuseUneQuantiteOuUnPrixNonPositif() {
        assertThrows(OffreInvalideException.class, () -> marche.proposerOffre(vente(0, 0.15)));
        assertThrows(OffreInvalideException.class, () -> marche.proposerOffre(vente(5, -1)));
    }

    @Test
    void refuseLaMemeOffreDeuxFois() throws OffreInvalideException {
        Offre offre = vente(5, 0.15);
        marche.proposerOffre(offre);

        assertThrows(OffreInvalideException.class, () -> marche.proposerOffre(offre));
    }

    // --- apparier ---

    @Test
    void executeUnEchangeEtDeplaceLArgent() throws OffreInvalideException {
        marche.proposerOffre(vente(10, 0.15));
        marche.proposerOffre(achat(10, 0.25));

        List<Transaction> creees = marche.apparier(date);

        assertEquals(1, creees.size());
        assertEquals(StatutTransaction.EXECUTEE, creees.get(0).getStatut());
        assertEquals(2.0, vendeur.getSolde(), 0.0001);
        assertEquals(98.0, acheteur.getSolde(), 0.0001);
        assertEquals(creees, marche.getTransactions());
    }

    @Test
    void gardeLeResteDUneOffreVendueEnPartie() throws OffreInvalideException {
        marche.proposerOffre(vente(10, 0.15));
        marche.proposerOffre(achat(4, 0.25));
        marche.proposerOffre(achat(20, 0.22));

        List<Transaction> creees = marche.apparier(date);

        assertEquals(2, creees.size());
        assertEquals(4, creees.get(0).getQuantite(), 0.0001);
        assertEquals(6, creees.get(1).getQuantite(), 0.0001);
    }

    @Test
    void neGardePasUnResteDuAuxArrondis() throws OffreInvalideException {
        marche.proposerOffre(vente(0.8, 0.15));
        marche.proposerOffre(achat(0.1, 0.30));
        marche.proposerOffre(achat(0.7, 0.25));
        marche.apparier(date);
        marche.proposerOffre(achat(5, 0.25));

        assertTrue(marche.apparier(date).isEmpty());
    }

    @Test
    void choisitLaVenteLaMoinsChereEnPremier() throws OffreInvalideException {
        MembreCommunaute moinsCher = new ProsommateurResidentiel("1", "Test", "brest");
        marche.proposerOffre(vente(5, 0.18));
        marche.proposerOffre(new Offre(moinsCher, TypeOffre.VENTE, 5, 0.10, date));
        marche.proposerOffre(achat(5, 0.25));

        List<Transaction> creees = marche.apparier(date);

        assertEquals(1, creees.size());
        assertEquals(moinsCher, creees.get(0).getVendeur());
    }

    @Test
    void nAppariePasSiLAcheteurProposeMoins() throws OffreInvalideException {
        marche.proposerOffre(vente(5, 0.30));
        marche.proposerOffre(achat(5, 0.10));

        assertTrue(marche.apparier(date).isEmpty());
    }

    @Test
    void unMembreNAchetePasASoiMeme() throws OffreInvalideException {
        marche.proposerOffre(vente(5, 0.15));
        marche.proposerOffre(new Offre(vendeur, TypeOffre.ACHAT, 5, 0.25, date));

        assertTrue(marche.apparier(date).isEmpty());
    }

    @Test
    void rejetteSiLeReseauEstSature() throws OffreInvalideException {
        marche.proposerOffre(vente(500, 0.15));
        marche.proposerOffre(achat(500, 0.25));

        Transaction transaction = marche.apparier(date).get(0);

        assertEquals(StatutTransaction.REJETEE_RESEAU, transaction.getStatut());
        assertEquals(100, acheteur.getSolde(), 0.0001);
    }

    @Test
    void utiliseLaNouvelleStrategie() throws OffreInvalideException {
        marche.setStrategie((vente, achat, ratio) -> ratio * 0.11);
        marche.proposerOffre(vente(10, 0.15));
        marche.proposerOffre(achat(5, 0.25));

        assertEquals(0.22, marche.apparier(date).get(0).getPrixUnitaire(), 0.0001);
    }

    @Test
    void gardeLePrixEntreLesDeuxLimites() throws OffreInvalideException {
        marche.setStrategie((vente, achat, ratio) -> 0.10);
        marche.proposerOffre(vente(5, 0.15));
        marche.proposerOffre(achat(5, 0.25));
        assertEquals(0.15, marche.apparier(date).get(0).getPrixUnitaire(), 0.0001);

        marche.setStrategie((vente, achat, ratio) -> 0.90);
        marche.proposerOffre(vente(5, 0.15));
        marche.proposerOffre(achat(5, 0.25));
        assertEquals(0.25, marche.apparier(date).get(0).getPrixUnitaire(), 0.0001);
    }

    // --- accepterOffre et retirerOffre ---

    @Test
    void accepteUneVente() throws OffreInvalideException {
        Offre vente = vente(5, 0.15);
        marche.proposerOffre(vente);
        marche.proposerOffre(achat(5, 0.25));

        assertEquals(StatutTransaction.EXECUTEE, marche.accepterOffre(vente).getStatut());
    }

    @Test
    void annuleSiLeSoldeEstInsuffisant() throws OffreInvalideException {
        MembreCommunaute sansArgent = new ProsommateurResidentiel("1", "Test", "brest");
        Offre achat = new Offre(sansArgent, TypeOffre.ACHAT, 5, 0.25, date);
        marche.proposerOffre(vente(5, 0.15));
        marche.proposerOffre(achat);

        assertEquals(StatutTransaction.ANNULEE, marche.accepterOffre(achat).getStatut());
        assertEquals(0, vendeur.getSolde(), 0.0001);
    }

    @Test
    void refuseDAccepterSansContrepartie() throws OffreInvalideException {
        Offre vente = vente(5, 0.30);
        marche.proposerOffre(vente);
        marche.proposerOffre(achat(5, 0.10));

        assertThrows(OffreInvalideException.class, () -> marche.accepterOffre(vente));
    }

    @Test
    void uneOffreRetireeNEstPlusDansLeCarnet() throws OffreInvalideException {
        Offre vente = vente(5, 0.15);
        marche.proposerOffre(vente);
        marche.retirerOffre(vente);

        assertThrows(OffreInvalideException.class, () -> marche.accepterOffre(vente));
    }
}