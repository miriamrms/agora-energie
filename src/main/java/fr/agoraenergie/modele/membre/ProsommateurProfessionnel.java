package fr.agoraenergie.modele.membre;

public class ProsommateurProfessionnel extends MembreCommunaute {

    /** numero officiel de l'entreprise. */
    private final String siret;
    /** Consommation maximale prévue  */
    private final double volumeMax;

    /** @throws IllegalArgumentException si le siret est vide ou le volume négatif*/

    public ProsommateurProfessionnel(String id, String nom, String adresse,
                                     String siret, double volumeMax) {
        super(id, nom, adresse);
        if (siret == null || volumeMax < 0) {
            throw new IllegalArgumentException("Entreprise invalide");
        }
        this.siret = siret;
        this.volumeMax = volumeMax;
    }

    /** @return le numero officiel de l'entreprise */
    public String getSiret() {
        return siret;
    }

    /** @return la consommation maximale prévue*/
    public double getVolumeMax() {
        return volumeMax;
    }

    /** @return la differnce entre production et consommation*/
    @Override
    public double calculerBilan() {
        return difference();
    }
}