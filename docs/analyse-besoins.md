# Partie 1 — Exercice 1 : analyse et spécification des besoins (questions 1 à 4)

## Question 1 — Acteurs du système

Un acteur est un **rôle** joué par une entité externe qui interagit directement avec le système, pas une personne précise.

| Acteur | Type | Catégorie | Rôle |
|---|---|---|---|
| **Organisateur de courses** | Humain | Principal | Utilise l'application en mode console : il gère les voitures, crée et configure la course, lance la simulation et consulte les résultats. C'est « l'utilisateur » du cahier des charges. |
| **Lanceur automatique** | Système externe | Principal | Démarre l'application en mode automatique, sans saisie, avec une course prédéfinie : script de lancement, pipeline Jenkins ou conteneur Docker. Il déclenche la simulation et récupère l'affichage et le code de sortie. |

Le cahier des charges ne prévoit ni authentification, ni plusieurs profils, ni système externe sollicité par l'application : il n'y a donc ni administrateur, ni acteur secondaire.

## Question 2 — Fonctionnalités par domaine fonctionnel

| Domaine | Fonctionnalité | Acteur |
|---|---|---|
| **Gestion des voitures** | Ajouter une voiture | Organisateur |
| | Afficher les voitures | Organisateur |
| | Rechercher une voiture par identifiant | Organisateur |
| | Modifier une voiture | Organisateur |
| | Supprimer une voiture | Organisateur |
| **Configuration de la course** | Créer une course | Organisateur |
| | Inscrire les voitures participantes | Organisateur |
| | Consulter la configuration de la course | Organisateur |
| **Simulation** | Démarrer la course | Organisateur |
| | Faire progresser les voitures tour par tour | (déclenchée par le démarrage) |
| | Afficher la progression des participants | (déclenchée par le démarrage) |
| | Détecter les arrivées et arrêter la simulation | (déclenchée par le démarrage) |
| **Résultats** | Établir le classement et désigner le gagnant | (déclenchée en fin de course) |
| | Consulter les résultats de la dernière course | Organisateur |
| **Exécution automatique** | Lancer une simulation automatique | Lanceur automatique |

La **validation des saisies** (vitesse, distance, identifiants, choix de menu) n'est pas une fonctionnalité à part : c'est une règle transverse, appliquée par chacune des fonctionnalités ci-dessus.

**Hors périmètre :** sauvegarde des données entre deux exécutions, interface graphique, plusieurs courses simultanées, gestion de plusieurs utilisateurs.

## Question 3 — Exigences fonctionnelles

Chaque exigence est atomique et vérifiable. La source renvoie à la section du cahier des charges (F1 à F5) ; la priorité suit la méthode MoSCoW.

### Gestion des voitures

| Id | Exigence | Source | Priorité |
|---|---|---|---|
| EF-01 | Le système enregistre une voiture à partir de son identifiant, de son nom, de sa marque et de sa vitesse en km/tour. | F1 | Must |
| EF-02 | Le système refuse l'ajout d'une voiture dont l'identifiant est déjà enregistré. | F5 | Must |
| EF-03 | Le système refuse une vitesse inférieure ou égale à 0. | F5 | Must |
| EF-04 | Le système affiche la liste de toutes les voitures enregistrées. | F1 | Must |
| EF-05 | Le système affiche la voiture dont l'identifiant est saisi, ou un message indiquant qu'aucune voiture ne correspond. | F1 | Must |
| EF-06 | Le système modifie le nom, la marque et la vitesse d'une voiture enregistrée ; l'identifiant n'est pas modifiable. | F1 | Must |
| EF-07 | Le système supprime une voiture enregistrée. | F1 | Must |
| EF-08 | Le système refuse la modification d'une voiture inscrite à une course non terminée. | F1 | Must |
| EF-09 | Le système refuse la suppression d'une voiture inscrite à une course non terminée. | F1 | Must |

### Configuration de la course

| Id | Exigence | Source | Priorité |
|---|---|---|---|
| EF-10 | Le système crée une course à partir d'un identifiant, d'un nom et d'une distance totale en km. | F2 | Must |
| EF-11 | Le système refuse une distance de course inférieure ou égale à 0. | F5 | Must |
| EF-12 | La création d'une course remplace la course précédente ainsi que ses résultats. | F2 | Must |
| EF-13 | Le système inscrit à la course une voiture enregistrée, choisie par l'organisateur. | F2 | Must |
| EF-14 | Le système refuse d'inscrire une voiture déjà inscrite à la course. | F2 | Must |
| EF-15 | Le système affiche l'identifiant, le nom, la distance et les participants de la course avant son démarrage. | F2 | Should |

### Simulation

| Id | Exigence | Source | Priorité |
|---|---|---|---|
| EF-16 | Le système refuse de démarrer une course comptant moins de deux voitures. | F2, F5 | Must |
| EF-17 | À chaque tour, le système augmente la distance de chaque voiture non arrivée d'une valeur égale à sa vitesse. | F3 | Must |
| EF-18 | Le système affiche, à chaque tour, la distance parcourue par chaque participant. | F3 | Should |
| EF-19 | Le système plafonne la distance affichée d'une voiture à la distance totale de la course. | F3 | Must |
| EF-20 | Le système considère qu'une voiture est arrivée dès que sa distance atteint la distance totale. | F3 | Must |
| EF-21 | Le système enregistre le numéro du tour au cours duquel chaque voiture arrive. | F4 | Must |
| EF-22 | Le système arrête la simulation lorsque toutes les voitures sont arrivées. | F3 | Must |

### Résultats

| Id | Exigence | Source | Priorité |
|---|---|---|---|
| EF-23 | Le système classe les voitures par numéro de tour d'arrivée croissant. | F4 | Must |
| EF-24 | Le système départage les voitures arrivées au même tour par temps d'arrivée théorique croissant, égal à distance totale ÷ vitesse. | F4 | Must |
| EF-25 | Le système départage les voitures encore à égalité par identifiant croissant. | F4 | Must |
| EF-26 | Le système désigne comme gagnante la voiture classée première. | F4 | Must |
| EF-27 | Le système affiche, pour chaque voiture, sa distance finale et le nombre de tours qu'il lui a fallu pour terminer. | F4 | Must |
| EF-28 | Le système affiche le nombre total de tours de la simulation. | F4 | Must |
| EF-29 | Le système affiche, sur demande, les résultats de la dernière course terminée, jusqu'à la création d'une nouvelle course. | F2, F4 | Must |

### Interface et exécution automatique

| Id | Exigence | Source | Priorité |
|---|---|---|---|
| EF-30 | Le système affiche un message d'erreur, puis de nouveau le menu, lorsque le choix saisi ne correspond à aucune option, y compris en cas de saisie non numérique. | F5 | Must |
| EF-31 | Lancé avec l'argument `--auto`, le système exécute une course prédéfinie et affiche ses résultats sans demander aucune saisie. | F3 | Must |

## Question 4 — Exigences non fonctionnelles

Chaque exigence est assortie d'un critère mesurable.

| Id | Catégorie | Exigence | Critère de vérification |
|---|---|---|---|
| NF-01 | Fiabilité | Aucune saisie (texte, nombre négatif, ligne vide) ne provoque l'arrêt inattendu du programme. | 0 arrêt sur l'ensemble des cas d'erreur du tableau d'essais. |
| NF-02 | Fiabilité | Une opération refusée laisse les données inchangées. | Après chaque refus, la liste des voitures et la course sont identiques à leur état précédent. |
| NF-03 | Fiabilité | En mode séquentiel, le classement est déterministe. | 10 exécutions successives de la même course donnent le même classement. |
| NF-04 | Maintenabilité | Le modèle, la logique de simulation et l'interface console sont séparés. | Aucune classe du modèle ne lit au clavier ni n'écrit à l'écran. |
| NF-05 | Maintenabilité | Les classes respectent l'encapsulation. | 100 % des attributs sont privés. |
| NF-06 | Maintenabilité | Le comportement est vérifié par des tests automatisés. | Au moins 5 tests (création, progression, arrivée, validation, classement), lancés par une seule commande et tous réussis avant chaque intégration dans `main`. |
| NF-07 | Utilisabilité | Chaque message d'erreur nomme la donnée refusée et la valeur attendue. | Exemple : « La vitesse doit être strictement positive. » ; vérifié sur tous les cas d'erreur du tableau d'essais. |
| NF-08 | Utilisabilité | Chaque fonctionnalité est accessible depuis le menu principal. | Au plus 2 choix successifs pour atteindre n'importe quelle fonctionnalité ; menu réaffiché après chaque opération. |
| NF-09 | Portabilité | L'application ne dépend que du JDK standard. | Compilation avec `javac` sans bibliothèque externe, hors tests. |
| NF-10 | Portabilité | L'application s'exécute sous Linux, dans un conteneur, sans modification. | En mode automatique, exécution complète dans un conteneur Docker avec un code de sortie égal à 0 ; aucun chemin absolu dans le code. |

## Contraintes imposées par le sujet

- Langage Java, compilation avec `javac`, environnement Linux.
- Application en mode console.
- Simulation séquentielle, sans threads, dans cette première partie.
- Versionnement avec Git et GitHub, intégration continue avec Jenkins, déploiement avec Docker.
