package service;

import java.io.PrintStream;

import modele.Voiture;

// Tâche d'une voiture : un thread par voiture fait avancer la voiture jusqu'à l'arrivée.
// On implémente Runnable (et pas extends Thread) pour séparer le métier du thread.
public class VoitureRunnable implements Runnable {
    private Voiture voiture;
    private int distanceTotale;
    private int delai; // en ms, identique pour toutes les voitures
    private ClassementPartage classement;
    private PrintStream sortie;

    // run() ne prend pas de paramètre : tout passe par le constructeur
    public VoitureRunnable(Voiture voiture, int distanceTotale, int delai, ClassementPartage classement,
            PrintStream sortie) {
        this.voiture = voiture;
        this.distanceTotale = distanceTotale;
        this.delai = delai;
        this.classement = classement;
        this.sortie = sortie;
    }

    // Méthodes
    @Override
    public void run() {
        int distance = 0;
        while (distance < distanceTotale) {
            // La voiture avance de sa vitesse, sans dépasser la distance totale
            distance = Math.min(distance + voiture.getVitesse(), distanceTotale);
            sortie.println("[" + voiture.getNom() + "] " + distance + " / " + distanceTotale + " km");

            if (distance < distanceTotale) {
                try {
                    // Le thread passe en TIMED_WAITING et laisse le processeur aux autres
                    Thread.sleep(delai);
                } catch (InterruptedException e) {
                    sortie.println("[" + voiture.getNom() + "] course interrompue");
                    return;
                }
            }
        }

        int rang = classement.enregistrer(voiture);
        sortie.println(voiture.getNom() + " franchit la ligne d'arrivée ! (rang " + rang + ")");
    }
}
