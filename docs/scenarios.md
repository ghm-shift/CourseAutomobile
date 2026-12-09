# Scénarios d'utilisation

## Scénario 1 : ajouter une voiture
- Acteur : utilisateur
- Étapes : 1. Il choisit « Ajouter une voiture » dans le menu. 2. Il saisit l'identifiant, le nom, la marque et la vitesse. 3. Le programme vérifie les données. 4. La voiture est enregistrée.
- Cas d'erreur : vitesse négative ou nulle, identifiant déjà utilisé, saisie non numérique. Le programme affiche un message et redemande.

## Scénario 2 : lancer une course
- Acteur : utilisateur
- Étapes : 1. Il crée une course (distance). 2. Il choisit les voitures. 3. Il lance la simulation. 4. Chaque tour, les voitures avancent. 5. Le classement final s'affiche.
- Cas d'erreur : moins de 2 voitures, aucune course créée.

## Scénario 3 : consulter, modifier, supprimer une voiture
- Acteur : utilisateur
- Étapes : 1. Il choisit l'action dans le menu. 2. Il indique l'identifiant de la voiture. 3. Le programme affiche, modifie ou supprime la voiture.
- Cas d'erreur : identifiant inconnu.