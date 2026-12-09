package service;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;

import modele.Voiture;

public class GestionVoitures {
    // LinkedHashMap : recherche directe par identifiant, et liste dans l'ordre d'ajout
    private Map<String, Voiture> voitures;
    private GestionCourses gestionCourses;

    public GestionVoitures(GestionCourses gestionCourses) {
        this.voitures = new LinkedHashMap<>();
        this.gestionCourses = gestionCourses;
    }

    // Méthodes
    public boolean existe(String identifiant) {
        return voitures.containsKey(nettoyer(identifiant));
    }

    public Voiture ajouterVoiture(String identifiant, String nom, String marque, int vitesse) {
        verifierTexte(identifiant, "L'identifiant");
        verifierTexte(nom, "Le nom");
        verifierTexte(marque, "La marque");
        identifiant = nettoyer(identifiant);
        if (existe(identifiant)) {
            throw new IllegalArgumentException("Une voiture porte déjà l'identifiant " + identifiant + ".");
        }
        if (vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit être strictement positive.");
        }

        Voiture v = new Voiture(identifiant, nom, marque, vitesse);
        voitures.put(identifiant, v);
        return v;
    }

    public List<Voiture> lister() {
        // Copie : l'appelant ne peut pas modifier la liste interne
        List<Voiture> liste = new ArrayList<>(voitures.values());
        return liste;
    }

    public Voiture rechercher(String identifiant) {
        identifiant = nettoyer(identifiant);
        Voiture v = voitures.get(identifiant);
        if (v == null) {
            throw new IllegalArgumentException("Aucune voiture ne porte l'identifiant " + identifiant + ".");
        }
        return v;
    }

    public void modifierVoiture(String identifiant, String nom, String marque, int vitesse) {
        Voiture v = rechercher(identifiant);
        verifierNonEngagee(v);
        // Toutes les vérifications avant la première modification :
        // une modification refusée laisse la voiture inchangée (NF-02)
        verifierTexte(nom, "Le nom");
        verifierTexte(marque, "La marque");
        if (vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit être strictement positive.");
        }

        v.setNom(nom);
        v.setMarque(marque);
        v.setVitesse(vitesse);
    }

    public void supprimerVoiture(String identifiant) {
        Voiture v = rechercher(identifiant);
        verifierNonEngagee(v);
        voitures.remove(v.getIdentifiant());
    }

    private void verifierNonEngagee(Voiture v) {
        if (gestionCourses.estEngagee(v)) {
            throw new IllegalStateException("La voiture " + v.getIdentifiant()
                    + " est inscrite à une course non terminée : elle ne peut pas être modifiée ni supprimée.");
        }
    }

    // Retire les espaces autour de l'identifiant : " V1" et "V1" désignent la même voiture
    private static String nettoyer(String identifiant) {
        if (identifiant == null) {
            return null;
        }
        return identifiant.trim();
    }

    private static void verifierTexte(String valeur, String donnee) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(donnee + " ne doit pas être vide.");
        }
    }
}
