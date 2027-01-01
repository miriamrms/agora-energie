package fr.agoraenergie.modele.membre;

public class ProsommateurResidentiel extends MembreCommunaute{
    /**
     * @param id identifiant unique
     * @param nom nom affiche
     * @param adresse adresse dans le reseau
     */
    public ProsommateurResidentiel(String id, String nom, String adresse) {
        super(id, nom, adresse);
    }

    /** @return production moins consommation, en kWh */
    @Override
    public double calculerBilan() {
        return difference();
    }
}
