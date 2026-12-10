package service;

import java.io.PrintStream;

import modele.Classement;
import modele.Course;
import modele.Voiture;

public class GestionCourses {
    private Course courseCourante; // une seule course à la fois, null tant qu'aucune n'est créée
    private SimulateurSequentiel simulateur;

    public GestionCourses(SimulateurSequentiel simulateur) {
        if (simulateur == null) {
            throw new IllegalArgumentException("Le simulateur ne doit pas être vide.");
        }
        this.courseCourante = null;
        this.simulateur = simulateur;
    }

    // Getters
    public Course getCourseCourante() { return courseCourante; }

    // Méthodes
    public Course creerCourse(String identifiant, String nom, int distanceTotale) {
        // Le constructeur de Course vérifie les données (EF-11) :
        // si elles sont invalides, l'ancienne course est conservée
        Course c = new Course(identifiant, nom, distanceTotale);
        // La nouvelle course remplace la précédente et ses résultats (EF-12)
        courseCourante = c;
        return c;
    }

    public void inscrire(Voiture voiture) {
        verifierCourseCreee();
        courseCourante.inscrire(voiture);
    }

    // Une voiture est engagée si elle est inscrite à la course courante non terminée (EF-08, EF-09)
    public boolean estEngagee(Voiture voiture) {
        if (courseCourante == null || courseCourante.estTerminee()) {
            return false;
        }
        return courseCourante.contient(voiture);
    }

    public Classement demarrerCourse(PrintStream sortie) {
        Course course = getCourseCourante();
        if (course == null) {
            throw new IllegalStateException("Aucune course n'a été créée.");
        }
        if (sortie == null) {
            throw new IllegalArgumentException("Le flux de sortie ne doit pas être vide.");
        }
        // Vérification avant tout changement d'état (EF-16)
        if (!course.peutDemarrer()) {
            if (course.estTerminee()) {
                throw new IllegalStateException("La course " + course.getIdentifiant()
                        + " est déjà terminée : créez une nouvelle course.");
            }
            throw new IllegalStateException("La course " + course.getIdentifiant()
                    + " doit compter au moins deux voitures pour démarrer.");
        }

        course.demarrer();
        Classement classement = simulateur.simuler(course, sortie);
        course.terminer(classement);
        return classement;
    }

    private void verifierCourseCreee() {
        if (courseCourante == null) {
            throw new IllegalStateException("Aucune course n'a été créée.");
        }
    }
}
