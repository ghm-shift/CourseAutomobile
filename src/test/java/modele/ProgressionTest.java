package modele;

// Test 2 : progression d'une voiture tour par tour
public class ProgressionTest {
    private static int echecs = 0;

    public static void main(String [] args) {
        Participation p = new Participation(new Voiture("V1", "Rapide", "Renault", 30));

        verifier(p.getDistanceParcourue() == 0, "la distance de départ est 0");

        p.avancer(100, 1);
        verifier(p.getDistanceParcourue() == 30, "après le tour 1, la distance est 30");

        p.avancer(100, 2);
        verifier(p.getDistanceParcourue() == 60, "après le tour 2, la distance est 60");

        p.avancer(100, 3);
        p.avancer(100, 4);
        verifier(p.getDistanceParcourue() == 100, "la distance est plafonnée à 100");

        p.avancer(100, 5);
        verifier(p.getDistanceParcourue() == 100, "une voiture arrivée n'avance plus");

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
