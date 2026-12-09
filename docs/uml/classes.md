# Partie 1 — Exercice 2, question 2 : diagramme de classes

Fichiers : `classes.puml` (source PlantUML), `classes.png` et `classes.svg` (images).

## Organisation en trois paquetages

| Paquetage | Classes | Responsabilité |
|---|---|---|
| `modele` | `Voiture`, `Course`, `Participation`, `Classement`, `EtatCourse` | Les données du domaine et leurs règles propres |
| `service` | `GestionVoitures`, `GestionCourses`, `SimulateurSequentiel` | Les règles de gestion et la simulation |
| `ui` | `MenuConsole`, `Main` | Les saisies, l'affichage et le lancement |

Seul le paquetage `ui` lit au clavier (NF-04). Le simulateur écrit la progression dans un `PrintStream` reçu en paramètre : l'écran en mode console, un flux de test dans les tests automatisés.

## Choix de conception

**Distance parcourue dans `Participation`** (choix demandé par le sujet). La distance parcourue et le tour d'arrivée dépendent d'une course, pas de la voiture. Une même voiture peut courir plusieurs courses successives, et la course recrée une `Participation` à chaque fois : la distance repart donc de 0 sans remise à zéro manuelle. `Voiture` ne garde que ses caractéristiques (identifiant, nom, marque, vitesse).

**Associations et multiplicités**

| Relation | Type | Justification |
|---|---|---|
| `Course` 1 — 0..* `Participation` | Composition | Une participation n'a pas de sens hors de sa course et disparaît avec elle. Au moins 2 participations sont exigées pour démarrer (EF-16), mais la course se construit voiture par voiture, d'où 0..*. |
| `Participation` 0..* — 1 `Voiture` | Association | Chaque participation désigne une voiture. Une voiture peut participer à plusieurs courses successives. |
| `GestionVoitures` 1 — 0..* `Voiture` | Agrégation | Les voitures sont enregistrées dans le parc, mais elles sont aussi référencées par les participations : la relation n'est pas exclusive. |
| `Course` 1 — 0..1 `Classement` | Composition | Le classement n'existe qu'après la fin de la course et disparaît avec elle. |
| `Classement` 0..1 — 1..* `Participation` {ordered} | Association | Le classement ordonne les participations de la course, du premier au dernier. |
| `GestionCourses` 1 — 0..1 `Course` | Composition | Une seule course à la fois : en créer une nouvelle remplace la précédente et ses résultats (EF-12). |
| `GestionVoitures` → `GestionCourses` | Association | Pour refuser la modification ou la suppression d'une voiture engagée dans une course non terminée (EF-08, EF-09). |

**États de la course.** L'énumération `EtatCourse` (`CONFIGUREE`, `EN_COURS`, `TERMINEE`) permet de refuser une inscription après le démarrage et de savoir si une course est « non terminée ».

**Classement.** Le constructeur de `Classement` trie les participations par tour d'arrivée, puis par temps théorique (`Participation.tempsTheorique`, égal à distance totale ÷ vitesse), puis par identifiant (EF-23 à EF-25).

## Où sont contrôlées les règles

| Règle | Contrôle |
|---|---|
| Identifiant de voiture unique (EF-02) | `GestionVoitures.ajouterVoiture`, et `existe` pour une vérification dès la saisie |
| Vitesse > 0 (EF-03) | `GestionVoitures.ajouterVoiture` et `Voiture.setVitesse` |
| Distance de course > 0 (EF-11) | Constructeur de `Course` |
| Pas d'inscription en double (EF-14) | `Course.inscrire` |
| Au moins deux voitures (EF-16) | `Course.demarrer`, avec `peutDemarrer` |
| Voiture engagée non modifiable (EF-08, EF-09) | `GestionVoitures.modifierVoiture` et `supprimerVoiture`, via `GestionCourses.estEngagee` |

Chaque refus lève une `IllegalArgumentException` (ou `IllegalStateException` pour un état de course incorrect) avec un message explicite, que `MenuConsole` affiche (NF-07).

## Cohérence avec les autres diagrammes

- Séquence « ajout d'une voiture » : mêmes participants (`MenuConsole`, `GestionVoitures`, `Voiture`) et mêmes méthodes (`existe`, `ajouterVoiture`).
- Les classes de la partie 2 (`VoitureRunnable`, classement partagé) viendront s'ajouter au paquetage `service` sans modifier ce modèle.
