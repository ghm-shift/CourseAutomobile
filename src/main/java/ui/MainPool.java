package ui;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import modele.Voiture;
import service.ClassementPartage;
import service.VoitureRunnable;

// Programme principal de l'exercice 4 : 10 voitures exécutées par un pool de 3 threads.
// Lancement : java -cp out ui.MainPool
public class MainPool {
    public static void main(String [] args) {
        int distanceTotale = 100;
        int delai = 500;       // ms entre deux déplacements
        int tailleDuPool = 3;  // nombre de threads du pool
        int attenteMaxSecondes = 120;

        List<Voiture> voitures = new ArrayList<>();
        voitures.add(new Voiture("V1", "Ferrari", "Ferrari", 20));
        voitures.add(new Voiture("V2", "BMW", "BMW", 15));
        voitures.add(new Voiture("V3", "Renault", "Renault", 10));
        voitures.add(new Voiture("V4", "Alpine", "Alpine", 15));
        voitures.add(new Voiture("V5", "Porsche", "Porsche", 25));
        voitures.add(new Voiture("V6", "Peugeot", "Peugeot", 12));
        voitures.add(new Voiture("V7", "Mercedes", "Mercedes", 18));
        voitures.add(new Voiture("V8", "Audi", "Audi", 16));
        voitures.add(new Voiture("V9", "Citroen", "Citroen", 11));
        voitures.add(new Voiture("V10", "McLaren", "McLaren", 22));

        System.out.println("========== COURSE AVEC POOL DE THREADS ==========");
        System.out.println("Distance : " + distanceTotale + " km");
        System.out.println(voitures.size() + " voitures pour " + tailleDuPool + " threads");

        ClassementPartage classement = new ClassementPartage();

        // Pool de taille fixe : 3 threads seulement, réutilisés pour toutes les voitures
        ExecutorService pool = Executors.newFixedThreadPool(tailleDuPool);

        // submit() ne crée pas de thread : la tâche est mise dans la file d'attente du pool.
        // Un thread libre du pool la prend dès qu'il a fini sa tâche précédente.
        for (Voiture v : voitures) {
            VoitureRunnable tache = new VoitureRunnable(v, distanceTotale, delai, classement, System.out);
            pool.submit(tache);
        }

        // shutdown() : le pool n'accepte plus de nouvelle tâche,
        // mais termine celles qui sont en cours ET celles qui attendent dans la file
        pool.shutdown();

        try {
            // awaitTermination() : main attend que toutes les tâches soient finies (au plus 120 s)
            boolean termine = pool.awaitTermination(attenteMaxSecondes, TimeUnit.SECONDS);
            if (!termine) {
                // Délai dépassé : on interrompt les voitures encore en course
                System.out.println("Délai dépassé : arrêt forcé du pool.");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            // main interrompu pendant l'attente : on arrête le pool et on remet le signal
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            System.out.println("Attente interrompue : la course est arrêtée.");
            return;
        }

        System.out.println();
        System.out.println("========== CLASSEMENT FINAL ==========");
        System.out.print(classement.toString());
        List<Voiture> arrivees = classement.getArrivees();
        System.out.println(arrivees.size() + " voitures arrivées sur " + voitures.size());
    }
}
