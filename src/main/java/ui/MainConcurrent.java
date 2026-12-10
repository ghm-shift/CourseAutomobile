package ui;

import java.util.List;
import java.util.ArrayList;

import modele.Voiture;
import service.ClassementPartage;
import service.VoitureRunnable;

// Programme principal de la partie 2 : course concurrente, un thread par voiture.
// Lancement : java -cp out ui.MainConcurrent
public class MainConcurrent {
    public static void main(String [] args) {
        int distanceTotale = 100;
        int delai = 500; // ms entre deux déplacements

        List<Voiture> voitures = new ArrayList<>();
        voitures.add(new Voiture("V1", "Ferrari", "Ferrari", 20));
        voitures.add(new Voiture("V2", "BMW", "BMW", 15));
        voitures.add(new Voiture("V3", "Renault", "Renault", 10));
        // Même vitesse que BMW : leur ordre d'arrivée peut changer d'une exécution à l'autre
        voitures.add(new Voiture("V4", "Alpine", "Alpine", 15));

        System.out.println("========== COURSE CONCURRENTE ==========");
        System.out.println("Distance : " + distanceTotale + " km");
        String participants = "";
        for (Voiture v : voitures) {
            if (!participants.isEmpty()) {
                participants = participants + ", ";
            }
            participants = participants + v.getNom();
        }
        System.out.println("Participants : " + participants);

        ClassementPartage classement = new ClassementPartage();
        for (Voiture v : voitures) {
            Thread t = new Thread(new VoitureRunnable(v, distanceTotale, delai, classement, System.out));
            // start() crée un nouveau thread qui exécute run() ; appeler run() directement
            // l'exécuterait dans le thread main, une voiture après l'autre
            t.start();
        }
        // Pas encore d'attente des threads : main se termine ici, les voitures continuent de rouler.
        // L'attente avec join() et l'affichage du classement final viennent avec l'exercice 3 (issue #14).
    }
}
