package modele;

// Test 3 : détection de l'arrivée
public class ArriveeTest {
    private static int echecs = 0;

    public static void main(String [] args) {
        Participation p = new Participation(new Voiture("V1", "Rapide", "Renault", 30));

        p.avancer(100, 1);
        p.avancer(100, 2);
        p.avancer(100, 3);
        verifier(!p.estArrivee(), "à 90 km sur 100, la voiture n'est pas arrivée");
        verifier(p.getTourArrivee() == 0, "le tour d'arrivée vaut 0 tant qu'elle n'est pas arrivée");

        p.avancer(100, 4);
        verifier(p.estArrivee(), "au tour 4, la voiture est arrivée");
        verifier(p.getTourArrivee() == 4, "le tour d'arrivée enregistré est 4");

        // Distance atteinte exactement : la voiture est aussi arrivée
        Participation q = new Participation(new Voiture("V2", "Eclair", "Peugeot", 50));
        q.avancer(100, 1);
        q.avancer(100, 2);
        verifier(q.estArrivee() && q.getTourArrivee() == 2, "100 km atteints exactement : arrivée au tour 2");

        terminer();
    }

    // Méthodes
    private static void verifier(boolean condition, String message) {
        if (condition) {
            System.out.println("  OK    " + message);
        } else {
            System.out.println("  ECHEC " + message);
            echecs++;
        }
    }

    private static void terminer() {
        if (echecs > 0) {
            System.exit(1);
        }
    }
}
