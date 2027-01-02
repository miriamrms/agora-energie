package fr.agoraenergie.modele.equipement;
import fr.agoraenergie.reseau.ZoneReseau;
public abstract class Equipement {
    private final String id;
    /** nom de l'equipement */
    private final String nom;
    /** la puissance maximale de l'equip */
    private final double puissNominale;
    /** un reseau qui permet de donner la meteo aux equip */
    private final ZoneReseau zone;
    /** voir si l'appareil est allumée ou pas */
    private boolean actif = true;
    protected Equipement(String id, String nom, double puissNominale, ZoneReseau zone) {
        if (id == null || zone == null || puissNominale < 0) {
            throw new IllegalArgumentException("equipement invalide");
        }
        this.id = id;
        this.nom = nom;
        this.puissNominale = puissNominale;
        this.zone = zone;
    }
    public String getId(){
        return id;
    }
    public String getNom() {
        return nom;}

    public double getPuissNominale() {
        return puissNominale;}

    public ZoneReseau getZone() {
        return zone;}

    public boolean estActif() {
        return actif;}

    /** @param actif vrai pour allumer l'appareil et faux pour eteindre */
    protected void setActif(boolean actif) {
        this.actif = actif;
    }
}
