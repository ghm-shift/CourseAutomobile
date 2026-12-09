# Diagrammes UML

Les sources sont écrites en PlantUML (`.puml`) ; les images `.png` et `.svg` sont générées à partir d'elles, pour le rapport.

Pour les régénérer :

```bash
java -jar plantuml.jar -Playout=smetana -charset UTF-8 -tpng docs/uml/*.puml
```

## Partie 1 — Exercice 2, question 1 : cas d'utilisation

Fichiers : `cas-utilisation.puml`, `cas-utilisation.png`

- **Acteurs :** l'Organisateur de courses (humain) et le Lanceur automatique (système externe : script, Jenkins ou Docker), tous deux principaux.
- **11 cas d'utilisation**, nommés verbe + complément. Au-delà de 7 ± 2 cas, ils sont regroupés en deux sous-systèmes : *Gestion des voitures* et *Courses*.
- **« include » :** *Démarrer une course* et *Lancer une simulation automatique* incluent toujours *Simuler la course*. Ce comportement commun est factorisé et ne s'exécute jamais seul.
- **« extend » :** *Consulter la configuration de la course* étend *Créer une course*. L'organisateur peut, s'il le souhaite, afficher la configuration avant le démarrage (scénario 1, étape 10). La création s'exécute aussi sans elle.

## Partie 1 — Exercice 2, question 3, diagramme 1 : ajout d'une voiture

Fichiers : `sequence-ajout-voiture.puml`, `sequence-ajout-voiture.png`

- **Participants :** l'Organisateur, `MenuConsole` (saisies et affichage), `GestionVoitures` (règles de gestion) et la `Voiture` créée.
- **Vérification de l'identifiant :** elle a lieu dès sa saisie, avant de demander les autres données. Un fragment `alt` sépare le cas « identifiant déjà enregistré » (EF-02) du cas « identifiant libre ».
- **Vitesse :** un fragment `loop` redemande la saisie tant qu'elle n'est pas numérique (EF-30). Un second `alt` traite la vitesse inférieure ou égale à 0, refusée par `GestionVoitures` (EF-03).
- **Séparation des responsabilités :** la règle « vitesse > 0 » est contrôlée par `GestionVoitures`, pas par l'interface (NF-04).

Les noms de classes et de méthodes (`existe`, `ajouterVoiture`) devront être repris tels quels dans le diagramme de classes (exercice 2, question 2).
