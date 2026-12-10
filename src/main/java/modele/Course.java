package modele;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private final String identifiant;
    private String nom;
    private int distanceTotale;
    private EtatCourse etat;
    private List<Participation> participations;
    private Classement classement; // null tant que la course n'est pas terminée

    public Course(String identifiant, String nom, int distanceTotale) {
        // Toutes les vérifications avant de créer la course
        verifierTexte(identifiant, "L'identifiant de la course");
        verifierTexte(nom, "Le nom de la course");
        if (distanceTotale <= 0) {
            throw new IllegalArgumentException("La distance de la course doit être strictement positive.");
        }

        this.identifiant = identifiant;
        this.nom = nom;
        this.distanceTotale = distanceTotale;
        this.etat = EtatCourse.CONFIGUREE;
        this.participations = new ArrayList<>();
        this.classement = null;
    }

    // Getters
    public String getIdentifiant() { return identifiant; }
    public String getNom() { return nom; }
    public int getDistanceTotale() { return distanceTotale; }
    public EtatCourse getEtat() { return etat; }
    public Classement getClassement() { return classement; }

    public List<Participation> getParticipations() {
        // Copie : l'appelant ne peut pas ajouter ou retirer de participation
        return new ArrayList<>(participations);
    }

    // Méthodes
    public void inscrire(Voiture voiture) {
        if (voiture == null) {
            throw new IllegalArgumentException("La voiture à inscrire ne doit pas être vide.");
        }
        if (etat != EtatCourse.CONFIGUREE) {
            throw new IllegalStateException("La course " + identifiant
                    + " a déjà démarré : impossible d'inscrire une voiture.");
        }
        if (contient(voiture)) {
            throw new IllegalArgumentException("La voiture " + voiture.getIdentifiant()
                    + " est déjà inscrite à la course " + identifiant + ".");
        }

        participations.add(new Participation(voiture));
    }

    // Comparaison par identifiant : une voiture n'est inscrite qu'une fois (EF-14)
    public boolean contient(Voiture voiture) {
        if (voiture == null) {
            return false;
        }
        for (Participation p : participations) {
            if (p.getVoiture().getIdentifiant().equals(voiture.getIdentifiant())) {
                return true;
            }
        }
        return false;
    }

    // Au moins deux voitures pour démarrer (EF-16)
    public boolean peutDemarrer() {
        return etat == EtatCourse.CONFIGUREE && participations.size() >= 2;
    }

    public void demarrer() {
        if (etat != EtatCourse.CONFIGUREE) {
            throw new IllegalStateException("La course " + identifiant + " a déjà démarré.");
        }
        if (participations.size() < 2) {
            throw new IllegalStateException("La course " + identifiant
                    + " doit compter au moins deux voitures pour démarrer.");
        }

        etat = EtatCourse.EN_COURS;
    }

    public void terminer(Classement classement) {
        if (classement == null) {
            throw new IllegalArgumentException("Le classement ne doit pas être vide.");
        }
        if (etat != EtatCourse.EN_COURS) {
            throw new IllegalStateException("La course " + identifiant + " n'est pas en cours.");
        }

        this.classement = classement;
        etat = EtatCourse.TERMINEE;
    }

    public boolean estTerminee() {
        return etat == EtatCourse.TERMINEE;
    }

    private static void verifierTexte(String valeur, String donnee) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(donnee + " ne doit pas être vide.");
        }
    }

    // Affichage avant le démarrage (EF-15)
    @Override
    public String toString() {
        String s = "Identifiant : " + identifiant + " | Nom : " + nom
                + " | Distance : " + distanceTotale + " km | État : " + etat + "\n";
        s = s + "Participants (" + participations.size() + ") :";
        for (Participation p : participations) {
            s = s + "\n  - " + p.getVoiture().getIdentifiant() + " (" + p.getVoiture().getNom()
                    + ", " + p.getVoiture().getVitesse() + " km/tour)";
        }
        return s;
    }
}
