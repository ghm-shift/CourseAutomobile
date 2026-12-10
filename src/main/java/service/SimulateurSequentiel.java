package service;

import java.io.PrintStream;

import modele.Classement;
import modele.Course;
import modele.Participation;

// Simulation tour par tour, dans un seul thread (partie 1).
// La progression est écrite dans le PrintStream reçu : l'écran ou un flux de test.
public class SimulateurSequentiel {

    // Méthodes
    public Classement simuler(Course course, PrintStream sortie) {
        if (course == null) {
            throw new IllegalArgumentException("La course à simuler ne doit pas être vide.");
        }
        if (sortie == null) {
            throw new IllegalArgumentException("Le flux de sortie ne doit pas être vide.");
        }

        sortie.println("Départ de la course " + course.getIdentifiant() + " (" + course.getNom()
                + ", " + course.getDistanceTotale() + " km)");

        // La simulation s'arrête quand toutes les voitures sont arrivées (EF-22)
        int tour = 0;
        while (!toutesArrivees(course)) {
            tour++;
            executerTour(course, tour);
            afficherTour(course, tour, sortie);
        }

        return new Classement(course.getParticipations(), course.getDistanceTotale(), tour);
    }

    // Chaque voiture non arrivée avance de sa vitesse (EF-17)
    private void executerTour(Course course, int tour) {
        for (Participation p : course.getParticipations()) {
            if (!p.estArrivee()) {
                p.avancer(course.getDistanceTotale(), tour);
            }
        }
    }

    private boolean toutesArrivees(Course course) {
        for (Participation p : course.getParticipations()) {
            if (!p.estArrivee()) {
                return false;
            }
        }
        return true;
    }

    // Distance de chaque participant à la fin du tour (EF-18)
    private void afficherTour(Course course, int tour, PrintStream sortie) {
        sortie.println("Tour " + tour + " :");
        for (Participation p : course.getParticipations()) {
            sortie.println("  " + p.getVoiture().getIdentifiant() + " (" + p.getVoiture().getNom() + ") : "
                    + p.getDistanceParcourue() + " / " + course.getDistanceTotale() + " km"
                    + (p.getTourArrivee() == tour ? " -> arrivée !" : ""));
        }
    }
}
