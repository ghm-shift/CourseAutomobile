# Scénarios d'utilisation

## Scénario 1 : création et configuration d'une course

**Acteur** : organisateur (utilisateur de l'application console)

**Préconditions**
- L'application est lancée et le menu principal est affiché.
- Des voitures sont enregistrées (au moins deux sont nécessaires pour pouvoir démarrer la course).

**Déroulement nominal**
1. L'utilisateur choisit « Créer une course » dans le menu.
2. L'application demande l'identifiant et le nom de la course.
3. L'utilisateur les saisit.
4. L'application demande la distance totale de la course (en km).
5. L'utilisateur saisit une distance strictement positive (EF-10, EF-11).
6. L'application affiche la liste des voitures enregistrées.
7. L'utilisateur sélectionne les voitures participantes, une par une, à l'aide de leur identifiant (EF-13).
8. L'application vérifie qu'au moins deux voitures participent et qu'aucune n'est inscrite deux fois (EF-14).
9. L'application enregistre la course, qui remplace la course précédente (EF-12), et remet à zéro la distance de chaque voiture.
10. L'utilisateur peut consulter les informations de la course (identifiant, nom, distance, participants) avant son démarrage (EF-15).

**Situations d'erreur**
- Distance non numérique : message d'erreur, nouvelle saisie demandée.
- Distance inférieure ou égale à 0 : saisie refusée avec un message explicite, nouvelle saisie demandée (EF-11).
- Identifiant de voiture inconnu : message d'erreur, nouvelle sélection.
- Voiture déjà inscrite à cette course : inscription refusée, message explicite (EF-14).
- Moins de deux voitures sélectionnées : la configuration est refusée, l'application demande d'ajouter des voitures.
- Choix invalide dans le menu (y compris texte au lieu d'un nombre) : message d'erreur, le menu est réaffiché (EF-30).

**Postconditions**
- Succès : une course configurée existe (identifiant, nom, distance, au moins deux voitures différentes) et est prête à être démarrée. La course précédente est remplacée.
- Échec : aucune nouvelle course n'est créée, la course précédente et ses résultats restent consultables.

## Scénario 2 : lancement d'une course et consultation du classement

**Acteur** : organisateur (utilisateur de l'application console)

**Préconditions**
- Une course est créée et configurée (scénario 1 réussi), avec au moins deux voitures.
- La course n'a pas encore été démarrée.

**Déroulement nominal**
1. L'utilisateur choisit « Démarrer la course » dans le menu.
2. L'application valide la configuration et initialise la distance de chaque voiture à 0.
3. L'application fait progresser la simulation tour par tour : à chaque tour, chaque voiture non arrivée avance de sa vitesse en km/tour (EF-17).
4. L'application affiche la progression de chaque participant à chaque tour. La distance affichée est plafonnée à la distance totale (EF-18, EF-19).
5. L'application détecte les voitures qui franchissent la ligne d'arrivée. Une voiture arrivée ne progresse plus (EF-20).
6. Quand toutes les voitures sont arrivées, la simulation s'arrête (EF-22).
7. L'application détermine le classement. Pour les voitures arrivées au même tour, on départage par temps théorique (distance totale ÷ vitesse), puis par identifiant (EF-23, EF-24, EF-25).
8. L'application affiche le gagnant, le classement, la distance finale de chaque voiture, le nombre de tours de chacune et le nombre total de tours (EF-26, EF-27, EF-28).
9. L'utilisateur peut consulter à nouveau les résultats de la dernière course depuis le menu (EF-29).

**Situations d'erreur**
- Aucune course créée : démarrage refusé avec un message explicite, retour au menu.
- Course comportant moins de deux voitures : démarrage refusé, message explicite (EF-16).
- Consultation des résultats avant la fin d'une course : message « aucun résultat disponible ».
- Tentative de modifier ou supprimer une voiture inscrite à une course non terminée : refusée, message explicite (EF-08, EF-09).
- Choix invalide dans le menu (y compris texte au lieu d'un nombre) : message d'erreur, le menu est réaffiché (EF-30).

**Postconditions**
- Succès : la course est terminée, toutes les voitures ont une position, le classement et le gagnant sont enregistrés et consultables jusqu'à la création d'une nouvelle course. Les voitures peuvent de nouveau être modifiées ou supprimées.
- Échec : aucun classement n'est produit, l'état précédent est conservé.