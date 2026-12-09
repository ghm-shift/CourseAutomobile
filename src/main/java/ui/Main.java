package ui;

import java.util.Scanner;

import service.GestionCourses;
import service.GestionVoitures;
import service.SimulateurSequentiel;

public class Main {
    public static void main(String [] args) {
        // Le mode automatique (--auto) est ajouté dans l'issue #13
        GestionCourses gestionCourses = new GestionCourses(new SimulateurSequentiel());
        GestionVoitures gestionVoitures = new GestionVoitures(gestionCourses);
        Scanner scanner = new Scanner(System.in);

        MenuConsole menu = new MenuConsole(gestionVoitures, gestionCourses, scanner);
        menu.lancer();
        scanner.close();
    }
}
