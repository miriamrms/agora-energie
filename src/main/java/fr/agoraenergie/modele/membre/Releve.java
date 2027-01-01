package fr.agoraenergie.modele.membre;
import java.time.LocalDate;
/** permet de creer le releve de consommation et de production d'un membre dans chaque jour*/

public class Releve {
    private final LocalDate date;
    private final double consommation;
    private final double production;
    /**
     * Permet de creer un releve d'un membre
     * @param date jour du relevé
     * @param consommation l'energie consommée en kwh
     * @param production l'energie produite en kwh
     * @throws IllegalArgumentException si la date est vide ou une valeur negative
     */
    public Releve(LocalDate date, double consommation, double production) {
        if (date == null || consommation < 0 || production < 0) {
            throw new IllegalArgumentException("Relevé invalide");
        }
        this.date = date;
        this.consommation = consommation;
        this.production = production;
    }
    /** retourne le jour de releve*/
    public LocalDate getDate( ){
        return date;
    }

    /** retourne la l'energie produite par le membre */
    public double getProduction(){
        return production;
    }

    /** retourne l'energie consommée par ce membre */
    public double getConsommation(){
        return consommation;
    }


}


