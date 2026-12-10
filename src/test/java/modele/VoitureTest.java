package modele;

// Test 1 : création d'une voiture
public class VoitureTest {
    private static int echecs = 0;

    public static void main(String [] args) {
        Voiture v = new Voiture("V1", "Rapide", "Renault", 30);

        verifier(v.getIdentifiant().equals("V1"), "l'identifiant est V1");
        verifier(v.getNom().equals("Rapide"), "le nom est Rapide");
        verifier(v.getMarque().equals("Renault"), "la marque est Renault");
        verifier(v.getVitesse() == 30, "la vitesse est 30");
        verifier(v.toString().contains("Vitesse : 30 km/tour"), "toString affiche la vitesse");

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
