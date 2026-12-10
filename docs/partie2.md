# Partie 2 — Programmation concurrente

## Choix retenu

La version concurrente est un **programme principal séparé**, `ui.MainConcurrent`, comme le permet le sujet. Le menu de la partie 1 reste inchangé.

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out ui.MainConcurrent
```

| Classe | Paquetage | Rôle |
|---|---|---|
| `VoitureRunnable` | `service` | Tâche d'une voiture : avance de sa vitesse, attend 500 ms, recommence jusqu'à l'arrivée, puis s'enregistre dans le classement. |
| `ClassementPartage` | `service` | Classement commun à tous les threads, dans l'ordre réel d'arrivée, protégé par `synchronized`. |
| `MainConcurrent` | `ui` | Crée quatre voitures, démarre un thread par voiture. |

Les voitures sont des objets `Voiture` de la partie 1 ; les threads ne les modifient pas, ils ne font que lire leur nom et leur vitesse. La distance parcourue est une variable locale de `run()`, propre à chaque thread.

## Exercice 1 — Création et exécution des threads

### Question 1 — Implémentation

`VoitureRunnable` implémente `Runnable` plutôt qu'étendre `Thread` : la classe décrit le travail d'une voiture, et le thread qui l'exécute est créé à part (`new Thread(new VoitureRunnable(...))`). Comme `run()` ne prend pas de paramètre, la voiture, la distance, le délai et le classement sont passés au constructeur.

Dans `run()`, à chaque étape, la voiture avance d'une distance égale à sa vitesse (plafonnée à la distance totale), affiche `[Nom] distance / total km`, puis appelle `Thread.sleep(500)` si elle n'est pas arrivée. `MainConcurrent` démarre un thread par voiture avec `start()`.

### Question 2 — Compréhension

**1. Différence entre `start()` et `run()`.** `start()` crée un nouveau thread et c'est ce nouveau thread qui exécute `run()` : les voitures roulent en même temps. Appeler `run()` directement est un simple appel de méthode, exécuté dans le thread courant (`main`) : la première voiture ferait toute la course, puis la deuxième, etc., comme en séquentiel.

**2. Pourquoi l'ordre d'affichage change d'une exécution à l'autre.** C'est l'ordonnanceur du système qui décide quel thread s'exécute, sur quel cœur et à quel moment. Quand plusieurs threads se réveillent après leur `sleep(500)` presque au même instant, l'ordre dans lequel ils reprennent la main n'est pas fixé et dépend de la charge de la machine. Les lignes affichées s'entrelacent donc différemment à chaque exécution.

**3. Ce qui se passe lors de `Thread.sleep()`.** Le thread est suspendu pendant au moins la durée indiquée : il passe dans l'état `TIMED_WAITING` et ne consomme pas de processeur, qui est laissé aux autres threads. À la fin du délai, il redevient `RUNNABLE` et attend que l'ordonnanceur le relance. Si un autre thread l'interrompt (`interrupt()`) pendant son sommeil, `sleep()` lève une `InterruptedException` : dans `VoitureRunnable`, on affiche alors « course interrompue » et on sort de `run()` avec `return`.

## Exercice 2 — Synchronisation des threads

### Question 1 — Implémentation

Quand une voiture atteint la distance totale, son thread appelle `classement.enregistrer(voiture)`. Cette méthode est `synchronized` : elle vérifie que la voiture n'est pas déjà dans la liste, l'ajoute, et renvoie son rang (0 si elle était déjà enregistrée). Le thread affiche alors « Nom franchit la ligne d'arrivée ! (rang N) ». Le rang affiché est un classement provisoire : l'attente de tous les threads et l'affichage du classement final relèvent de l'exercice 3.

### Question 2 — Compréhension

**1. Ressource partagée.** C'est une donnée à laquelle plusieurs threads accèdent en même temps, et qu'au moins l'un d'eux modifie. Dans l'application, c'est la liste `arrivees` de `ClassementPartage` : les quatre threads y ajoutent leur voiture. Les objets `Voiture` sont aussi partagés, mais seulement en lecture, ce qui ne pose pas de problème.

**2. Race condition.** Il y a race condition quand le résultat dépend de l'ordre exact dans lequel les threads s'entrelacent. `enregistrer()` fait deux opérations : vérifier que la voiture est absente, puis l'ajouter. Sans protection, deux threads qui arrivent en même temps pourraient tous deux lire la taille de la liste avant que l'autre ait ajouté sa voiture : ils obtiendraient le même rang, une voiture pourrait être perdue ou enregistrée deux fois, et une `ArrayList` modifiée par deux threads à la fois peut même se retrouver dans un état incohérent.

**3. Rôle de `synchronized`.** Une méthode `synchronized` prend le verrou de l'objet avant de s'exécuter : un seul thread à la fois peut être dans `enregistrer()` (ou dans `getArrivees()`) pour un même classement. Les autres attendent (état `BLOCKED`) que le verrou soit libéré, à la sortie de la méthode, même en cas d'exception. La vérification et l'ajout se font donc d'un seul bloc, sans qu'un autre thread s'intercale.

**4. Méthode synchronisée ou bloc synchronisé.** Une méthode `synchronized` verrouille `this` pendant toute la méthode. Un bloc `synchronized (objet) { ... }` ne verrouille que les lignes du bloc, et sur l'objet choisi : on peut réduire la zone protégée au strict nécessaire, ou utiliser un verrou privé que le code extérieur ne peut pas prendre. Ici la méthode entière est courte et ne touche que la liste, donc une méthode synchronisée suffit et reste plus lisible.

**5. Deux voitures de même vitesse.** BMW et Alpine roulent toutes deux à 15 km par déplacement. Sur six exécutions de `MainConcurrent`, l'ordre a changé :

| Exécution | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|
| Rang 2 | Alpine | Alpine | Alpine | BMW | BMW | Alpine |
| Rang 3 | BMW | BMW | BMW | Alpine | Alpine | BMW |

Ferrari est toujours première et Renault toujours dernière. Le classement n'est donc pas toujours le même. En partie 1, deux voitures arrivées au même tour sont départagées par une règle fixe : temps théorique, puis identifiant (EF-24, EF-25). BMW (V2) serait donc toujours devant Alpine (V4), et le résultat est déterministe (NF-03). En partie 2, le classement est l'ordre réel dans lequel les threads appellent `enregistrer()` : les deux threads font leur dernier déplacement au même moment, et c'est l'ordonnanceur qui décide lequel prend le verrou en premier.
