# Partie 3 — Exercice 4 : Exploitation, supervision et analyse

## Question 1 — Mise en œuvre

Le conteneur est lancé sans l'option `--rm`, avec un nom, pour rester consultable après son arrêt :

```bash
docker run --name course-automobile-run course-automobile
```

### 1. Afficher les conteneurs, y compris arrêtés

```bash
docker ps -a
```

`docker ps` seul n'affiche que les conteneurs en cours d'exécution. L'option `-a` ajoute les conteneurs arrêtés. Notre conteneur `course-automobile-run` apparaît avec le statut `Exited (0)` : il s'est arrêté normalement après la course.

![docker ps -a](../captures/partie3-ex4-conteneur/q1-docker-ps-a.png)

### 2. Consulter les logs de la simulation

```bash
docker logs course-automobile-run
```

Cette commande affiche tout ce que le programme a écrit sur sa sortie standard : la configuration de la course, les tours, le vainqueur (V2 Eclair) et le classement final.

![docker logs](../captures/partie3-ex4-conteneur/q1-docker-logs.png)

### 3. Vérifier le code de sortie

```bash
docker inspect course-automobile-run --format "{{.State.ExitCode}}"
```

La commande affiche `0` : le programme s'est terminé sans erreur (convention Unix : 0 = succès).

![code de sortie](../captures/partie3-ex4-conteneur/q1-exit-code.png)

### 4. Pipeline Jenkins de bout en bout

Capture du pipeline Jenkins exécuté de bout en bout : compilation, tests, package, archivage, puis construction de l'image, lancement du conteneur et vérification.

![pipeline Jenkins](../captures/partie3-ex4-conteneur/q1-jenkins-pipeline.png)

## Question 2 — Compréhension

### 1. Deploy, Operate, Monitor

| Phase | Rôle | Dans notre projet |
|---|---|---|
| **Deploy** | Mettre une version en service. | Construire l'image (`docker build`) et lancer le conteneur (`docker run`), automatisé par les stages Docker de Jenkins. |
| **Operate** | Faire tourner et gérer l'application en production. | Lister, démarrer, arrêter ou relancer les conteneurs (`docker ps -a`, `docker stop`, `docker start`). |
| **Monitor** | Surveiller l'état et le comportement pour détecter les problèmes. | Lire les logs (`docker logs`) et vérifier le code de sortie (`docker inspect`). |

### 2. Pourquoi les logs sont essentiels au diagnostic

Un conteneur n'a pas d'écran et peut disparaître ou s'arrêter sans que personne ne regarde. Les logs sont la seule trace de ce que l'application a fait : ils permettent de comprendre ce qui s'est passé avant une erreur, de reproduire un problème et de savoir où il se situe (la ligne d'erreur, l'étape en cause). Sans logs, on sait seulement que le conteneur est arrêté, pas pourquoi.

### 3. L'arrêt du conteneur après une course est-il un échec ?

Non. Notre application est un programme qui a un début et une fin : une fois la course terminée, elle s'arrête normalement. Ce qui distingue un succès d'un échec, c'est le **code de sortie** et les logs. Ici, le conteneur est en `Exited (0)` et les logs montrent le classement final : c'est un succès. Un échec serait un code différent de 0 ou une exception dans les logs. Ce n'est pas comme un serveur web, qui doit rester actif en permanence : pour lui, un arrêt serait anormal.
