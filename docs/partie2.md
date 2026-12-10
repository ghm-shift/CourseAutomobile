# Partie 2 — Programmation concurrente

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

## Choix retenu (mise à jour)

Lancement (Windows, cmd, depuis la racine du dépôt) :

```bat
javac -encoding UTF-8 -d out src\main\java\modele\*.java src\main\java\service\*.java src\main\java\ui\*.java
java -cp out ui.MainConcurrent
java -cp out ui.MainPool
```

| Classe | Paquetage | Rôle |
|---|---|---|
| `VoitureRunnable` | `service` | Tâche d'une voiture : affiche le thread qui l'exécute, avance de sa vitesse, attend 500 ms, recommence jusqu'à l'arrivée, puis s'enregistre dans le classement. |
| `ClassementPartage` | `service` | Classement commun à tous les threads, dans l'ordre réel d'arrivée, protégé par `synchronized`. |
| `MainConcurrent` | `ui` | Crée quatre voitures, démarre un thread par voiture, les attend toutes avec `join()`, puis affiche le classement final (exercices 1 à 3). |
| `MainPool` | `ui` | Crée dix voitures et les confie à un pool de trois threads (`newFixedThreadPool(3)`), attend la fin du pool, puis affiche le classement final (exercice 4). |

## Exercice 3 — Attente de fin des threads

### Question 1 — Implémentation

`MainConcurrent` garde chaque `Thread` créé dans une liste `threads`. Il démarre d'abord tous les threads avec `start()`, puis parcourt la liste et appelle `join()` sur chacun. Les deux boucles sont séparées exprès : si l'on faisait `start()` puis `join()` dans la même boucle, `main` attendrait la fin de la première voiture avant de lancer la deuxième, et la course redeviendrait séquentielle.

Quand la boucle des `join()` est terminée, tous les threads sont finis : le classement ne peut plus changer. `main` l'affiche alors avec `classement.toString()` et donne le vainqueur avec `getArrivees().get(0)`.

`join()` peut lever une `InterruptedException` si `main` est interrompu pendant qu'il attend. Dans ce cas, on remet le signal d'interruption avec `Thread.currentThread().interrupt()` (l'exception l'a effacé), on interrompt les voitures encore en course, on affiche « Attente interrompue » et on sort sans afficher de classement incomplet. Le même `Thread.currentThread().interrupt()` a été ajouté dans le `catch` de `VoitureRunnable`, comme suggéré lors de la relecture de la #34.

Sortie obtenue (extrait de la fin) :

```
[Alpine] 100 / 100 km
[BMW] 100 / 100 km
[Renault] 70 / 100 km
Alpine franchit la ligne d'arrivée ! (rang 2)
BMW franchit la ligne d'arrivée ! (rang 3)
[Renault] 80 / 100 km
[Renault] 90 / 100 km
[Renault] 100 / 100 km
Renault franchit la ligne d'arrivée ! (rang 4)

========== CLASSEMENT FINAL ==========
1. Ferrari
2. Alpine
3. BMW
4. Renault
Vainqueur : Ferrari
```

Le classement final s'affiche toujours en dernier, après l'arrivée de Renault : c'est l'effet de `join()`. La course dure environ 4,6 s, soit la durée de la voiture la plus lente (10 déplacements, 9 pauses de 500 ms), et pas la somme des quatre.

### Question 2 — Compréhension

**1. Rôle de `join()`.** `t.join()` bloque le thread qui l'appelle (ici `main`) jusqu'à ce que le thread `t` soit terminé. Il sert à attendre un résultat avant de l'utiliser. Sans `join()` (version de l'exercice 2), `main` arrivait à la fin de sa méthode tout de suite après les `start()` : il ne pouvait pas afficher le classement final, puisque les voitures roulaient encore. Avec `join()` sur chaque thread, `main` reprend seulement quand les quatre voitures sont arrivées, et le classement est alors complet. Si le thread est déjà fini, `join()` rend la main immédiatement.

**2. États RUNNABLE, WAITING et TIMED_WAITING.**

| État | Signification | Dans l'application |
|---|---|---|
| `RUNNABLE` | Le thread s'exécute, ou il est prêt et attend que l'ordonnanceur lui donne un cœur. | Une voiture qui calcule sa distance et affiche sa ligne. `main` pendant qu'il crée et démarre les threads. |
| `WAITING` | Le thread attend **sans limite de temps** qu'un autre thread fasse quelque chose. | `main` bloqué dans `t.join()` : il attend la fin de la voiture `t`. |
| `TIMED_WAITING` | Le thread attend, mais **avec une durée maximale**. | Une voiture dans `Thread.sleep(500)`. Aussi `main` dans `pool.awaitTermination(120, SECONDS)` (exercice 4). |

Dans les deux états d'attente, le thread ne consomme pas de processeur. Une voiture passe donc sans arrêt de `RUNNABLE` (elle avance) à `TIMED_WAITING` (elle dort 500 ms), puis repasse à `RUNNABLE`. À la fin de `run()`, le thread passe à l'état `TERMINATED`, et c'est ce passage qui réveille `main` dans `join()`.

**3. Différence entre `sleep()` et `join()`.**

| | `Thread.sleep(500)` | `t.join()` |
|---|---|---|
| Qui attend ? | Le thread courant, sur lui-même. | Le thread courant, sur un autre thread `t`. |
| Fin de l'attente | Au bout d'une durée fixe. | Quand `t` est terminé, quel que soit le temps que ça prend. |
| État pendant l'attente | `TIMED_WAITING` | `WAITING` (ou `TIMED_WAITING` avec `join(ms)`) |
| Usage ici | Simuler le temps entre deux déplacements d'une voiture. | Que `main` attende toutes les voitures avant d'afficher le classement. |

Les deux lèvent une `InterruptedException` si le thread est interrompu pendant l'attente. Remplacer les `join()` par un `sleep()` « assez long » serait une erreur : on ne sait pas à l'avance combien de temps les threads mettront.

## Exercice 4 — Pool de threads

### Question 1 — Implémentation

`MainPool` crée dix voitures et un pool avec `Executors.newFixedThreadPool(3)`. Pour chaque voiture, il crée un `VoitureRunnable` (la même classe qu'aux exercices précédents, sans modification de sa logique) et le confie au pool avec `pool.submit(tache)`. `submit()` ne crée pas de thread : il met la tâche dans la file d'attente du pool. Les trois threads du pool prennent les tâches dans l'ordre de la file ; quand un thread a fini une voiture, il prend la suivante.

Ensuite :
1. `pool.shutdown()` : le pool refuse toute nouvelle tâche, mais termine celles en cours et celles déjà dans la file.
2. `pool.awaitTermination(120, TimeUnit.SECONDS)` : `main` attend que toutes les tâches soient finies (au plus 120 s). C'est l'équivalent de la boucle des `join()`.
3. Si le délai est dépassé (`awaitTermination` renvoie `false`), on appelle `pool.shutdownNow()` pour interrompre les voitures encore en course.
4. Si `main` est interrompu pendant l'attente, on appelle `shutdownNow()` et on remet le signal avec `Thread.currentThread().interrupt()`.
5. Le classement final est affiché avec `classement.toString()`.

Sortie obtenue (extraits) :

```
========== COURSE AVEC POOL DE THREADS ==========
Distance : 100 km
10 voitures pour 3 threads
BMW prend le départ (pool-1-thread-2)
Ferrari prend le départ (pool-1-thread-1)
Renault prend le départ (pool-1-thread-3)
...
Ferrari franchit la ligne d'arrivée ! (rang 1)
Alpine prend le départ (pool-1-thread-1)
...
BMW franchit la ligne d'arrivée ! (rang 2)
Porsche prend le départ (pool-1-thread-2)
...
McLaren franchit la ligne d'arrivée ! (rang 9)
Citroen franchit la ligne d'arrivée ! (rang 10)

========== CLASSEMENT FINAL ==========
1. Ferrari
2. BMW
3. Renault
4. Porsche
5. Alpine
6. Mercedes
7. Audi
8. Peugeot
9. McLaren
10. Citroen
10 voitures arrivées sur 10
```

Seuls trois noms de threads apparaissent (`pool-1-thread-1` à `3`), et chaque nouvelle voiture prend le départ juste après l'arrivée d'une autre, sur le thread qui vient de se libérer. La course dure environ 11,6 s, contre 4,6 s pour quatre voitures avec un thread chacune.

### Question 2 — Compréhension

**1. Intérêt d'un pool de threads.** Créer un thread coûte cher (mémoire pour sa pile, travail du système). Un pool crée un nombre fixe de threads une seule fois et les **réutilise** pour une suite de tâches. On sépare ainsi **ce qu'il faut faire** (les `Runnable`) de **qui le fait** (les threads du pool). On **limite** aussi le nombre de threads actifs : avec 1 000 voitures, `new Thread` en créerait 1 000, alors que le pool en garde 3. Enfin, l'`ExecutorService` fournit l'attente et l'arrêt prêts à l'emploi (`shutdown`, `awaitTermination`, `shutdownNow`), au lieu de gérer soi-même une liste de threads et des `join()`.

**2. 10 voitures pour 3 threads.** Au départ, seules trois voitures roulent (les trois premières soumises : Ferrari, BMW, Renault). Les sept autres attendent dans la file du pool, sans thread. Dès qu'une voiture arrive, son thread se libère et prend la voiture suivante de la file. Il n'y a donc jamais plus de trois voitures en course en même temps. Conséquence sur le classement : il ne dépend plus seulement de la vitesse, mais aussi de **l'ordre de soumission**. Porsche, la plus rapide (25 km par déplacement), finit 3e ou 4e car elle n'a pris le départ qu'après l'arrivée de BMW. Citroen, partie en dernier, finit dernière. Sur trois exécutions, seuls les rangs 3 et 4 (Renault et Porsche, qui arrivent presque au même moment) ont changé.

**3. `shutdown()` et `shutdownNow()`.**

| | `shutdown()` | `shutdownNow()` |
|---|---|---|
| Nouvelles tâches | Refusées. | Refusées. |
| Tâches en cours | Continuent jusqu'au bout. | Interrompues (`interrupt()` sur chaque thread). |
| Tâches en file d'attente | Exécutées. | Retirées de la file, jamais lancées. Elles sont renvoyées dans une `List<Runnable>`. |
| Retour | Immédiat, n'attend pas la fin. | Immédiat, n'attend pas la fin. |
| Usage ici | Arrêt normal : toutes les voitures finissent la course. | Arrêt d'urgence : délai dépassé ou `main` interrompu. |

Aucune des deux méthodes n'attend : il faut appeler `awaitTermination()` ensuite. `shutdownNow()` ne force pas l'arrêt : il envoie une interruption, et la tâche doit y réagir. C'est ce que fait `VoitureRunnable` : `sleep()` lève `InterruptedException`, la voiture affiche « course interrompue » et sort de `run()`. Essai : avec un `shutdownNow()` lancé 1,2 s après le départ, les trois voitures en course ont affiché « course interrompue », `shutdownNow()` a renvoyé les 7 tâches jamais lancées, et le classement est resté vide.

**4. Comparaison des deux stratégies.**

| Critère | Un thread par voiture (`MainConcurrent`) | Pool de 3 threads (`MainPool`) |
|---|---|---|
| Nombre de threads | Autant que de voitures. | Fixe (3), quel que soit le nombre de voitures. |
| Voitures en course en même temps | Toutes. | 3 au maximum. |
| Durée de la course | Celle de la voiture la plus lente (4,6 s pour 4 voitures). | Plus longue, les voitures passent par vagues (11,6 s pour 10 voitures). |
| Sens du classement | Reflète la vitesse : toutes partent en même temps. | Dépend aussi de l'ordre de soumission : la plus rapide peut finir 4e. |
| Attente de la fin | Liste de `Thread` + `join()` sur chacun. | `shutdown()` + `awaitTermination()`. |
| Montée en charge | Mauvaise : 1 000 voitures = 1 000 threads. | Bonne : le nombre de threads reste maîtrisé. |
| Code | Simple, tout est visible. | Moins de gestion manuelle des threads. |

Pour une **course**, où toutes les voitures doivent partir en même temps pour que le classement ait un sens, la stratégie « un thread par voiture » est la bonne. Le pool est préférable pour un grand nombre de **tâches indépendantes**, quand l'ordre et la simultanéité comptent moins que la maîtrise des ressources. Avec un pool de 10 threads pour 10 voitures, on retrouverait le comportement de `MainConcurrent`.
