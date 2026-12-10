package ui;

import java.util.List;
import java.util.ArrayList;

import modele.Voiture;
import service.ClassementPartage;
import service.VoitureRunnable;

// Programme principal de la partie 2 : course concurrente, un thread par voiture.
// Exercice 3 : main attend toutes les voitures avec join() puis affiche le classement final.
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

        // On garde chaque thread dans une liste pour pouvoir l'attendre ensuite
        List<Thread> threads = new ArrayList<>();
        for (Voiture v : voitures) {
            Thread t = new Thread(new VoitureRunnable(v, distanceTotale, delai, classement, System.out));
            threads.add(t);
            // start() crée un nouveau thread qui exécute run() ; appeler run() directement
            // l'exécuterait dans le thread main, une voiture après l'autre
            t.start();
        }

        // join() : main se met en attente (état WAITING) jusqu'à la fin de chaque thread.
        // On démarre d'abord tous les threads, puis on les attend : les voitures roulent en même temps.
        try {
            for (Thread t : threads) {
                t.join();
            }
        } catch (InterruptedException e) {
            // main a été interrompu pendant l'attente : on remet le signal d'interruption
            // et on arrête les voitures encore en course
            Thread.currentThread().interrupt();
            System.out.println("Attente interrompue : la course est arrêtée.");
            for (Thread t : threads) {
                t.interrupt();
            }
            return;
        }

        // Ici, tous les threads sont terminés : le classement est complet et ne bouge plus
        System.out.println();
        System.out.println("========== CLASSEMENT FINAL ==========");
        System.out.print(classement.toString());
        List<Voiture> arrivees = classement.getArrivees();
        System.out.println("Vainqueur : " + arrivees.get(0).getNom());
    }
}
