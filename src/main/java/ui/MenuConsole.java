package ui;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import modele.Voiture;
import service.GestionCourses;
import service.GestionVoitures;

public class MenuConsole {
    private GestionVoitures gestionVoitures;
    private GestionCourses gestionCourses;
    private Scanner scanner;

    public MenuConsole(GestionVoitures gestionVoitures, GestionCourses gestionCourses, Scanner scanner) {
        this.gestionVoitures = gestionVoitures;
        this.gestionCourses = gestionCourses;
        this.scanner = scanner;
    }

    // Méthodes
    public void lancer() {
        boolean continuer = true;
        try {
            while (continuer) {
                afficherMenu();
                String choix = lireTexte("Votre choix : ");
                switch (choix) {
                    case "1" -> ajouterVoiture();
                    case "2" -> afficherVoitures();
                    case "3" -> rechercherVoiture();
                    case "4" -> modifierVoiture();
                    case "5" -> supprimerVoiture();
                    case "6", "7", "8", "9", "10" -> System.out.println("Fonction disponible prochainement.");
                    case "0" -> continuer = false;
                    default -> System.out.println("Choix invalide : entrez un nombre entre 0 et 10.");
                }
            }
        } catch (NoSuchElementException e) {
            // Plus rien à lire (entrée fermée, Ctrl+D) : on quitte proprement au lieu de planter (NF-01)
            System.out.println();
        }
        System.out.println("Au revoir.");
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== Course automobile =====");
        System.out.println("-- Voitures --");
        System.out.println(" 1. Ajouter une voiture");
        System.out.println(" 2. Afficher les voitures");
        System.out.println(" 3. Rechercher une voiture");
        System.out.println(" 4. Modifier une voiture");
        System.out.println(" 5. Supprimer une voiture");
        System.out.println("-- Course --");
        System.out.println(" 6. Créer une course");
        System.out.println(" 7. Inscrire une voiture à la course");
        System.out.println(" 8. Afficher la course");
        System.out.println(" 9. Démarrer la course");
        System.out.println("10. Afficher les résultats");
        System.out.println(" 0. Quitter");
    }

    private void ajouterVoiture() {
        String identifiant = lireTexte("Identifiant : ");
        // L'identifiant est vérifié dès sa saisie, avant de demander le reste (EF-02)
        if (gestionVoitures.existe(identifiant)) {
            System.out.println("Une voiture porte déjà l'identifiant " + identifiant + ".");
            return;
        }
        String nom = lireTexte("Nom : ");
        String marque = lireTexte("Marque : ");
        int vitesse = lireEntier("Vitesse (km/tour) : ");
        try {
            Voiture v = gestionVoitures.ajouterVoiture(identifiant, nom, marque, vitesse);
            System.out.println("Voiture ajoutée : " + v);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void afficherVoitures() {
        List<Voiture> voitures = gestionVoitures.lister();
        if (voitures.isEmpty()) {
            System.out.println("Aucune voiture enregistrée.");
            return;
        }
        for (Voiture v : voitures) {
            System.out.println(v);
        }
    }

    private void rechercherVoiture() {
        String identifiant = lireTexte("Identifiant : ");
        try {
            System.out.println(gestionVoitures.rechercher(identifiant));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void modifierVoiture() {
        String identifiant = lireTexte("Identifiant de la voiture à modifier : ");
        try {
            Voiture v = gestionVoitures.rechercher(identifiant);
            System.out.println("Voiture actuelle : " + v);
            String nom = lireTexte("Nouveau nom : ");
            String marque = lireTexte("Nouvelle marque : ");
            int vitesse = lireEntier("Nouvelle vitesse (km/tour) : ");
            gestionVoitures.modifierVoiture(identifiant, nom, marque, vitesse);
            System.out.println("Voiture modifiée : " + v);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void supprimerVoiture() {
        String identifiant = lireTexte("Identifiant de la voiture à supprimer : ");
        try {
            gestionVoitures.supprimerVoiture(identifiant);
            System.out.println("Voiture " + identifiant + " supprimée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private int lireEntier(String message) {
        // Redemande tant que la saisie n'est pas un nombre entier (EF-30)
        while (true) {
            String saisie = lireTexte(message);
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                System.out.println("Saisie invalide : un nombre entier est attendu.");
            }
        }
    }

    private String lireTexte(String message) {
        System.out.print(message);
        String saisie = scanner.nextLine().trim();
        return saisie;
    }
}
