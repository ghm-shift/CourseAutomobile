package service;

import java.io.OutputStream;
import java.io.PrintStream;

import modele.Course;
import modele.Voiture;

// Test 4 : validation des données saisies
public class ValidationTest {
    private static int echecs = 0;

    public static void main(String [] args) {
        GestionCourses gestionCourses = new GestionCourses(new SimulateurSequentiel());
        GestionVoitures gestionVoitures = new GestionVoitures(gestionCourses);

        // Données valides acceptées
        gestionVoitures.ajouterVoiture("V1", "Rapide", "Renault", 30);
        verifier(gestionVoitures.existe("V1"), "une voiture valide est ajoutée");

        // Données invalides refusées
        verifierRefus(() -> gestionVoitures.ajouterVoiture("V2", "Eclair", "Peugeot", 0), "vitesse 0 refusée");
        verifierRefus(() -> gestionVoitures.ajouterVoiture("V2", "Eclair", "Peugeot", -5), "vitesse négative refusée");
        verifierRefus(() -> gestionVoitures.ajouterVoiture("", "Eclair", "Peugeot", 35), "identifiant vide refusé");
        verifierRefus(() -> gestionVoitures.ajouterVoiture("V2", " ", "Peugeot", 35), "nom vide refusé");
        verifierRefus(() -> gestionVoitures.ajouterVoiture("V1", "Autre", "Fiat", 20), "identifiant en double refusé");
        verifierRefus(() -> new Course("C1", "Grand Prix", 0), "distance de course 0 refusée");

        // Une course avec une seule voiture ne démarre pas
        gestionCourses.creerCourse("C1", "Grand Prix", 100);
        gestionCourses.inscrire(gestionVoitures.rechercher("V1"));
        PrintStream rien = new PrintStream(OutputStream.nullOutputStream());
        verifierRefus(() -> gestionCourses.demarrerCourse(rien), "course à une seule voiture refusée");
        verifierRefus(() -> gestionCourses.inscrire(new Voiture("V1", "Rapide", "Renault", 30)),
                "même voiture inscrite deux fois refusée");

        verifier(gestionVoitures.lister().size() == 1, "les refus n'ont ajouté aucune voiture");

        terminer();
    }

    // Méthodes
    private static void verifierRefus(Runnable action, String message) {
        try {
            action.run();
            verifier(false, message);
        } catch (IllegalArgumentException | IllegalStateException e) {
            verifier(true, message);
        }
    }

    private static void verifier(boolean condition, String message) {
        if (condition) {
            System.out.println("  OK    " + message);
        } else {
            System.out.println("  ECHEC " + message);
            echecs++;
        }
    }

    private static void terminer() {
        if (echecs > 0) {
            System.exit(1);
        }
    }
}
