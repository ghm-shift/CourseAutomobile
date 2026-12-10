# Essais fonctionnels

Partie 1, exercice 3, question 3. Essais réalisés le 9 décembre 2026 sur la version de `develop` contenant le menu complet et le mode `--auto`.

Lancement :

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out ui.Main          # menu console
java -cp out ui.Main --auto   # mode automatique
```

Jeu de données commun, sauf indication contraire :

- **V1** : nom Rapide, marque Renault, vitesse 45 km/tour.
- **V2** : nom Lent, marque Peugeot, vitesse 30 km/tour.
- **C1** : nom GP, distance 100 km.

Après chaque opération, le menu est réaffiché (NF-08) ; ce n'est pas répété dans la colonne « Résultat obtenu ».

## Situations normales

| N° | Cas testé | Données saisies | Résultat attendu | Résultat obtenu |
|---|---|---|---|---|
| N01 | Ajouter une voiture (EF-01) | 1, V1, Rapide, Renault, 45 | La voiture est enregistrée | « Voiture ajoutée : Identifiant : V1 \| Nom : Rapide \| Marque : Renault \| Vitesse : 45 km/tour » |
| N02 | Afficher les voitures (EF-04) | V1 et V2 ajoutées, puis 2 | Les deux voitures, dans l'ordre d'ajout | V1 puis V2, une ligne par voiture |
| N03 | Rechercher une voiture (EF-05) | 3, V2 | La fiche de V2 | « Identifiant : V2 \| Nom : Lent \| Marque : Peugeot \| Vitesse : 30 km/tour » |
| N04 | Modifier une voiture (EF-06) | 4, V2, Tortue, Fiat, 20 | Nom, marque et vitesse changés, identifiant inchangé | « Voiture modifiée : Identifiant : V2 \| Nom : Tortue \| Marque : Fiat \| Vitesse : 20 km/tour » |
| N05 | Supprimer une voiture (EF-07) | 5, V1, puis 2 | V1 n'apparaît plus | « Voiture V1 supprimée. », la liste ne contient plus que V2 |
| N06 | Créer une course (EF-10) | 6, C1, GP, 100 | La course est créée, sans participant | « Course créée : C1 (GP, 100 km) » |
| N07 | Inscrire des voitures et afficher la course (EF-13, EF-15) | 7, V1 ; 7, V2 ; 8 | La course affiche ses deux participants | « Participants (2) : V1 (Rapide, 45 km/tour), V2 (Lent, 30 km/tour) », état CONFIGUREE |
| N08 | Démarrer la course (EF-17 à EF-22) | 9 | Progression tour par tour, distance plafonnée à 100, arrêt quand toutes les voitures sont arrivées | 4 tours affichés ; V1 arrive au tour 3, V2 au tour 4 ; aucune distance au-delà de 100 km |
| N09 | Classement final (EF-23, EF-26 à EF-28) | Suite de N08 | V1 gagnante, distances finales, tours et nombre total de tours | « Gagnant : V1 (Rapide) », 1. V1 (3 tours), 2. V2 (4 tours), « Nombre total de tours : 4 » |
| N10 | Consulter les résultats (EF-29) | 10, après N08 | Le classement de la dernière course | Même classement que N09 |
| N11 | Nouvelle course après une course terminée (EF-12) | 6, C2, Sprint, 50 ; 10 ; 8 | C2 remplace C1 et ses résultats | « La course C2 n'est pas encore terminée. », C2 sans participant |
| N12 | Supprimer une voiture après la fin de la course | 5, V1, après N08 | Suppression acceptée : la course est terminée | « Voiture V1 supprimée. » |
| N13 | Départage par temps théorique (EF-24) | `--auto` : V2 à 35 km/tour et V4 à 34 km/tour arrivent au tour 3 | V2 devant V4 | 1. V2 (Eclair), 2. V4 (Comete), 3. V1, 4. V3 ; 5 tours |
| N14 | Mode automatique (EF-31, NF-10) | `java -cp out ui.Main --auto`, entrée clavier fermée | La course s'exécute sans saisie, code de sortie 0 | Course et classement affichés, code de sortie 0 |
| N15 | Résultat déterministe (NF-03) | `--auto` lancé 3 fois | Même sortie à chaque fois | Sorties identiques (même empreinte md5) |

## Situations d'erreur

| N° | Cas testé | Données saisies | Résultat attendu | Résultat obtenu |
|---|---|---|---|---|
| E01 | Choix hors plage (EF-30) | 42 | Message d'erreur, puis le menu | « Choix invalide : entrez un nombre entre 0 et 10. » |
| E02 | Choix non numérique (EF-30) | abc | Message d'erreur, puis le menu | « Choix invalide : entrez un nombre entre 0 et 10. » |
| E03 | Choix vide (EF-30) | Entrée seule | Message d'erreur, puis le menu | « Choix invalide : entrez un nombre entre 0 et 10. » |
| E04 | Identifiant déjà enregistré (EF-02) | 1, V1 (V1 existe) | Refus dès la saisie de l'identifiant | « Une voiture porte déjà l'identifiant V1. » ; ni nom, ni marque, ni vitesse demandés |
| E05 | Identifiant existant entouré d'espaces | 1, « &nbsp;V1&nbsp; » | Même refus que E04 | « Une voiture porte déjà l'identifiant V1. » |
| E06 | Identifiant vide ou fait d'espaces | 1, Entrée, puis 2 | Refus dès la saisie de l'identifiant, aucune voiture enregistrée | « L'identifiant ne doit pas être vide. » ; ni nom, ni marque, ni vitesse demandés ; puis « Aucune voiture enregistrée. » |
| E07 | Nom vide | 1, V1, Entrée, B, 10 | Refus | « Le nom ne doit pas être vide. » |
| E08 | Vitesse non numérique (EF-30) | 1, V1, A, B, vite, 10 | La vitesse est redemandée | « Saisie invalide : un nombre entier est attendu. », puis la voiture est ajoutée avec 10 |
| E09 | Vitesse nulle (EF-03, NF-02) | 1, V1, A, B, 0, puis 2 | Refus, aucune voiture enregistrée | « La vitesse doit être strictement positive. », puis « Aucune voiture enregistrée. » |
| E10 | Vitesse négative (EF-03) | 1, V1, A, B, -5 | Refus | « La vitesse doit être strictement positive. » |
| E11 | Rechercher une voiture inconnue (EF-05) | 3, V9 | Message indiquant qu'aucune voiture ne correspond | « Aucune voiture ne porte l'identifiant V9. » |
| E12 | Modifier une voiture inconnue | 4, V9 | Refus | « Aucune voiture ne porte l'identifiant V9. » |
| E13 | Modifier avec une vitesse nulle (NF-02) | 4, V1, X, Y, 0, puis 3, V1 | Refus, V1 inchangée | « La vitesse doit être strictement positive. », V1 garde Rapide, Renault, 45 |
| E14 | Supprimer une voiture inconnue | 5, V9 | Refus | « Aucune voiture ne porte l'identifiant V9. » |
| E15 | Distance de course nulle (EF-11) | 6, C1, GP, 0, puis 8 | Refus, aucune course créée | « La distance de la course doit être strictement positive. », puis « Aucune course n'a été créée. » |
| E16 | Distance non numérique (EF-30) | 6, C1, GP, loin, 100 | La distance est redemandée | « Saisie invalide : un nombre entier est attendu. », puis la course est créée |
| E17 | Inscrire sans course créée | 7, V1 | Refus | « Aucune course n'a été créée. » |
| E18 | Inscrire une voiture inconnue | 7, V9 | Refus | « Aucune voiture ne porte l'identifiant V9. » |
| E19 | Inscrire deux fois la même voiture (EF-14) | 7, V1 ; 7, V1 | Second refus | « La voiture V1 est déjà inscrite à la course C1. » |
| E20 | Démarrer sans course créée | 9 | Refus | « Aucune course n'a été créée. » |
| E21 | Démarrer avec une seule voiture (EF-16) | 7, V1 ; 9 | Refus | « La course C1 doit compter au moins deux voitures pour démarrer. » |
| E22 | Modifier une voiture inscrite (EF-08) | 7, V1 ; 4, V1, X, Y, 10 | Refus | « La voiture V1 est inscrite à une course non terminée : elle ne peut pas être modifiée ni supprimée. » |
| E23 | Supprimer une voiture inscrite (EF-09) | 7, V1 ; 5, V1 | Refus | Même message que E22 |
| E24 | Inscrire après le départ | 7, V1 après N08 | Refus | « La course C1 a déjà démarré : impossible d'inscrire une voiture. » |
| E25 | Redémarrer une course terminée | 9 après N08 | Refus | « La course C1 est déjà terminée : créez une nouvelle course. » |
| E26 | Résultats d'une course non terminée | 6, C1, GP, 100 ; 10 | Message explicite | « La course C1 n'est pas encore terminée. » |
| E27 | Résultats sans course | 10 | Message explicite | « Aucune course n'a été créée. » |
| E28 | Entrée fermée en pleine saisie (NF-01) | 1, V1, puis fin de l'entrée (Ctrl+D) | Arrêt propre, sans erreur Java | « Au revoir. », code de sortie 0 |
| E29 | Argument inconnu | `java -cp out ui.Main --truc` | Message d'utilisation, code de sortie 1 | « Argument inconnu : --truc », « Utilisation : java ui.Main [--auto] », code 1 |

## Bilan

Les 44 essais donnent le résultat attendu. Aucune saisie n'a provoqué d'arrêt inattendu du programme (NF-01), chaque refus laisse les données inchangées (NF-02) et chaque message d'erreur nomme la donnée refusée (NF-07).

Correction apportée pendant les essais : au premier passage, un identifiant vide (E06) n'était refusé qu'après la saisie du nom, de la marque et de la vitesse, car seul le doublon était vérifié dès la saisie de l'identifiant. Le menu refuse désormais aussi l'identifiant vide dès sa saisie, et l'essai E06 a été relancé.
