package modele;

public class Voiture {
    private final String identifiant;
    private String nom;
    private String marque;
    private int vitesse;

    public Voiture(String identifiant, String nom, String marque, int vitesse) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.marque = marque;
        verifierVitesse(vitesse);
        this.vitesse = vitesse;
    }

    // Getters
    public String getIdentifiant() { return identifiant; }
    public String getNom() { return nom; }
    public String getMarque() { return marque; }
    public int getVitesse() { return vitesse; }

    // Setters (pas de setIdentifiant : l'identifiant n'est pas modifiable, EF-06)
    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public void setVitesse(int vitesse) {
        verifierVitesse(vitesse);
        this.vitesse = vitesse;
    }

    // Méthodes
    private static void verifierVitesse(int vitesse) {
        if (vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit être strictement positive.");
        }
    }

    @Override
    public String toString() {
        String s = "Identifiant : " + identifiant + " | Nom : " + nom + " | Marque : " + marque
                + " | Vitesse : " + vitesse + " km/tour";
        return s;
    }
}
