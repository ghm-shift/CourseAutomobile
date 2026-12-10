package service;

import java.util.List;
import java.util.ArrayList;

import modele.Voiture;

// Classement commun à tous les threads : c'est la ressource partagée de la partie 2.
// Les voitures y sont rangées dans l'ordre réel de leur arrivée.
public class ClassementPartage {
    private List<Voiture> arrivees;

    public ClassementPartage() {
        this.arrivees = new ArrayList<>();
    }

    // Méthodes
    // synchronized : un seul thread à la fois peut vérifier puis ajouter (pas de race condition).
    // Renvoie le rang de la voiture, ou 0 si elle était déjà enregistrée.
    public synchronized int enregistrer(Voiture voiture) {
        if (arrivees.contains(voiture)) {
            return 0;
        }
        arrivees.add(voiture);
        return arrivees.size();
    }

    public synchronized List<Voiture> getArrivees() {
        // Copie : l'appelant lit le classement sans bloquer les autres threads ensuite
        List<Voiture> copie = new ArrayList<>(arrivees);
        return copie;
    }

    @Override
    public synchronized String toString() {
        String s = "";
        int rang = 1;
        for (Voiture v : arrivees) {
            s = s + rang + ". " + v.getNom() + "\n";
            rang++;
        }
        return s;
    }
}
