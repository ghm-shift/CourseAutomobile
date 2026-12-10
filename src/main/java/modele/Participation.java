package modele;

// La distance parcourue dépend d'une course, pas de la voiture :
// une nouvelle Participation est créée à chaque inscription, la distance repart donc de 0.
public class Participation {
    private final Voiture voiture;
    private int distanceParcourue;
    private int tourArrivee; // 0 tant que la voiture n'est pas arrivée

    public Participation(Voiture voiture) {
        if (voiture == null) {
            throw new IllegalArgumentException("La voiture ne doit pas être vide.");
        }
        this.voiture = voiture;
        this.distanceParcourue = 0;
        this.tourArrivee = 0;
    }

    // Getters
    public Voiture getVoiture() { return voiture; }
    public int getDistanceParcourue() { return distanceParcourue; }
    public int getTourArrivee() { return tourArrivee; }

    // Méthodes
    public boolean estArrivee() {
        return tourArrivee > 0;
    }

    // Fait avancer la voiture de sa vitesse pendant le tour donné (EF-17)
    public void avancer(int distanceTotale, int tour) {
        if (distanceTotale <= 0) {
            throw new IllegalArgumentException("La distance totale doit être strictement positive.");
        }
        if (tour <= 0) {
            throw new IllegalArgumentException("Le numéro de tour doit être strictement positif.");
        }
        // Une voiture arrivée ne progresse plus (EF-20)
        if (estArrivee()) {
            return;
        }

        distanceParcourue = distanceParcourue + voiture.getVitesse() + 1;
        if (distanceParcourue >= distanceTotale) {
            // Distance plafonnée à la distance totale (EF-19), tour d'arrivée enregistré (EF-21)
            distanceParcourue = distanceTotale;
            tourArrivee = tour;
        }
    }

    // Temps d'arrivée théorique = distance totale ÷ vitesse (EF-24)
    public double tempsTheorique(int distanceTotale) {
        return (double) distanceTotale / voiture.getVitesse();
    }

    @Override
    public String toString() {
        String s = voiture.getIdentifiant() + " (" + voiture.getNom() + ") : "
                + distanceParcourue + " km";
        if (estArrivee()) {
            s = s + " | arrivée au tour " + tourArrivee;
        }
        return s;
    }
}
