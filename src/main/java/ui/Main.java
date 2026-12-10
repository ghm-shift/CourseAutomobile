package ui;

import java.util.Scanner;

import modele.Classement;
import modele.Course;
import modele.Voiture;
import service.GestionCourses;
import service.GestionVoitures;
import service.SimulateurSequentiel;

public class Main {
    public static void main(String [] args) {
        // Avec --auto : course prédéfinie, sans aucune saisie (EF-31), pour Jenkins et Docker
        if (args.length > 0) {
            if (args[0].equals("--auto")) {
                int code = lancerModeAutomatique();
                System.exit(code);
            }
            System.out.println("Argument inconnu : " + args[0]);
            System.out.println("Utilisation : java ui.Main [--auto]");
            System.exit(1);
        }

        GestionCourses gestionCourses = new GestionCourses(new SimulateurSequentiel());
        GestionVoitures gestionVoitures = new GestionVoitures(gestionCourses);
        Scanner scanner = new Scanner(System.in);

        MenuConsole menu = new MenuConsole(gestionVoitures, gestionCourses, scanner);
        menu.lancer();
        scanner.close();
    }

    // Renvoie le code de sortie : 0 si la course s'est terminée, 1 sinon
    private static int lancerModeAutomatique() {
        System.out.println("===== Course automobile : mode automatique =====");
        GestionCourses gestionCourses = new GestionCourses(new SimulateurSequentiel());
        GestionVoitures gestionVoitures = new GestionVoitures(gestionCourses);

        try {
            // V2 et V4 arrivent au même tour : V2, plus rapide, passe devant (EF-24)
            gestionVoitures.ajouterVoiture("V1", "Rapide", "Renault", 30);
            gestionVoitures.ajouterVoiture("V2", "Eclair", "Peugeot", 35);
            gestionVoitures.ajouterVoiture("V3", "Tortue", "Fiat", 20);
            gestionVoitures.ajouterVoiture("V4", "Comete", "Citroen", 34);

            Course course = gestionCourses.creerCourse("C1", "Grand Prix", 100);
            for (Voiture v : gestionVoitures.lister()) {
                gestionCourses.inscrire(v);
            }
            System.out.println(course);
            System.out.println();

            Classement classement = gestionCourses.demarrerCourse(System.out);
            System.out.println();
            System.out.println(classement);

            if (course.estTerminee()) {
                return 0;
            }
            return 1;
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
            return 1;
        }
    }
}
