package modele;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Classement {
    private final List<Participation> rangs;
    private final int nombreToursTotal;

    public Classement(List<Participation> participations, int distanceTotale, int nombreToursTotal) {
        // Toutes les vérifications avant de construire le classement
        if (participations == null || participations.isEmpty()) {
            throw new IllegalArgumentException("Le classement doit contenir au moins une participation.");
        }
        if (distanceTotale <= 0) {
            throw new IllegalArgumentException("La distance totale doit être strictement positive.");
        }
        if (nombreToursTotal <= 0) {
            throw new IllegalArgumentException("Le nombre de tours doit être strictement positif.");
        }

        // Copie : le tri ne modifie pas la liste de la course
        this.rangs = new ArrayList<>(participations);
        // Tri par tour d'arrivée (EF-23), puis temps théorique (EF-24), puis identifiant (EF-25)
        this.rangs.sort(Comparator
                .comparingInt(Participation::getTourArrivee)
                .thenComparingDouble((Participation p) -> p.tempsTheorique(distanceTotale))
                .thenComparing((Participation p) -> p.getVoiture().getIdentifiant()));
        this.nombreToursTotal = nombreToursTotal;
    }

    // Getters
    public int getNombreToursTotal() { return nombreToursTotal; }

    public List<Participation> getRangs() {
        // Copie : l'appelant ne peut pas modifier l'ordre du classement
        return new ArrayList<>(rangs);
    }

    // Méthodes
    // La voiture gagnante est la première du classement (EF-26)
    public Participation getGagnant() {
        return rangs.get(0);
    }

    @Override
    public String toString() {
        Participation gagnant = getGagnant();
        String s = "Gagnant : " + gagnant.getVoiture().getIdentifiant()
                + " (" + gagnant.getVoiture().getNom() + ")\n";
        s = s + "Classement :\n";
        int rang = 1;
        for (Participation p : rangs) {
            s = s + "  " + rang + ". " + p.getVoiture().getIdentifiant()
                    + " (" + p.getVoiture().getNom() + ")"
                    + " | Distance finale : " + p.getDistanceParcourue() + " km"
                    + " | Tours : " + p.getTourArrivee() + "\n";
            rang++;
        }
        s = s + "Nombre total de tours : " + nombreToursTotal;
        return s;
    }
}
