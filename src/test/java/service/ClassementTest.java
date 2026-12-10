package service;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

import modele.Classement;
import modele.Participation;
import modele.Voiture;

// Test 5 : cohérence du classement (version séquentielle, résultat toujours le même)
public class ClassementTest {
    private static int echecs = 0;

    public static void main(String [] args) {
        GestionCourses gestionCourses = new GestionCourses(new SimulateurSequentiel());
        gestionCourses.creerCourse("C1", "Grand Prix", 100);
        gestionCourses.inscrire(new Voiture("V1", "Rapide", "Renault", 30));
        gestionCourses.inscrire(new Voiture("V2", "Eclair", "Peugeot", 35));
        gestionCourses.inscrire(new Voiture("V3", "Tortue", "Fiat", 20));
        gestionCourses.inscrire(new Voiture("V4", "Comete", "Citroen", 34));

        PrintStream rien = new PrintStream(OutputStream.nullOutputStream());
        Classement classement = gestionCourses.demarrerCourse(rien);
        List<Participation> rangs = classement.getRangs();

        verifier(rangs.size() == 4, "les quatre voitures sont classées");
        verifier(identifiants(rangs).equals("V2 V4 V1 V3"), "l'ordre est V2 V4 V1 V3");
        verifier(classement.getGagnant().getVoiture().getIdentifiant().equals("V2"), "le gagnant est V2");
        verifier(classement.getNombreToursTotal() == 5, "la course dure 5 tours");
        verifier(gestionCourses.getCourseCourante().estTerminee(), "la course est terminée");

        boolean toutesA100 = true;
        boolean toursCroissants = true;
        for (int i = 0; i < rangs.size(); i++) {
            if (rangs.get(i).getDistanceParcourue() != 100) {
                toutesA100 = false;
            }
            if (i > 0 && rangs.get(i).getTourArrivee() < rangs.get(i - 1).getTourArrivee()) {
                toursCroissants = false;
            }
        }
        verifier(toutesA100, "toutes les voitures finissent à 100 km");
        verifier(toursCroissants, "les tours d'arrivée sont dans l'ordre croissant");

        // Égalité parfaite (même vitesse) : départage par identifiant
        gestionCourses.creerCourse("C2", "Duel", 100);
        gestionCourses.inscrire(new Voiture("B", "Bleue", "Fiat", 25));
        gestionCourses.inscrire(new Voiture("A", "Rouge", "Fiat", 25));
        Classement duel = gestionCourses.demarrerCourse(rien);
        verifier(identifiants(duel.getRangs()).equals("A B"), "à égalité, A passe devant B");

        terminer();
    }

    // Méthodes
    private static String identifiants(List<Participation> rangs) {
        String s = "";
        for (Participation p : rangs) {
            if (!s.isEmpty()) {
                s = s + " ";
            }
            s = s + p.getVoiture().getIdentifiant();
        }
        return s;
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
