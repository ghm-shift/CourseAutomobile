# Partie 3 — Exercice 2 : intégration continue avec Jenkins

## Question 1 — Le pipeline

Le pipeline est décrit dans le fichier `Jenkinsfile`, à la racine du dépôt. Il est versionné avec le code : chaque modification du pipeline passe par une pull request, comme le reste du projet.

| Étape | Commande | Ce qu'elle vérifie |
|---|---|---|
| Récupération des sources | `checkout scm`, fait automatiquement par Jenkins | La version poussée sur GitHub, et non celle d'un poste personnel |
| Informations Git | `git log -1 --oneline` | Le commit exact qui est vérifié |
| Compilation | `javac` sur `src/main/java` | Le code compile, sans bibliothèque externe (NF-09) |
| Tests | `./test.sh` | Les tests automatisés passent (NF-06) |
| Package | `jar --create` | Le livrable `course-automobile.jar` est produit |
| Archivage | `archiveArtifacts` | Le jar est conservé dans Jenkins pour chaque build réussi |

**Échec du pipeline.** `javac` et `test.sh` renvoient un code de sortie non nul en cas d'erreur. Jenkins arrête alors le pipeline : le build est rouge (FAILURE) et les étapes suivantes ne sont pas exécutées, donc aucun jar n'est livré.

**Script de tests.** `test.sh` compile l'application et les tests, puis lance chaque classe `*Test` de `src/test/java`. Chaque classe de test est un programme Java qui se termine avec un code non nul en cas d'échec. Le même script sert en local et dans Jenkins : le verdict est le même partout.

**Déclenchement.** Le job surveille la branche `main`. Le bloc `triggers { pollSCM('H/5 * * * *') }` fait interroger GitHub par Jenkins environ toutes les 5 minutes ; un build démarre s'il détecte un nouveau commit. Un webhook serait immédiat, mais GitHub ne peut pas joindre un Jenkins installé sur `localhost`.

### Configuration du job

- New Item → `CourseAutomobile` → **Pipeline**.
- Pipeline → **Pipeline script from SCM** ; SCM : Git.
- Repository URL : `https://github.com/ghm-shift/CourseAutomobile.git` ; Credentials : `github-token`.
- Branch Specifier : `*/main` ; Script Path : `Jenkinsfile`.

### Démonstration : un build en échec, puis un build réussi

1. Pousser sur `main` une version dont un test échoue : le build devient rouge, la console indique la classe de test en échec.
2. Corriger et pousser : le build suivant redevient vert, et le jar est archivé.

Les captures des deux builds (vue des étapes et Console Output) vont dans le rapport.

## Question 2 — CI, livraison continue, déploiement continu

| Notion | Définition | Dans ce projet |
|---|---|---|
| **Intégration continue (CI)** | Chaque modification poussée est automatiquement compilée et testée. | Chaque commit sur `main` déclenche compilation et tests dans Jenkins. |
| **Livraison continue** | Chaque version qui passe la CI produit un livrable prêt à être mis en production ; la mise en production reste une décision humaine. | Le jar archivé par Jenkins, puis l'image Docker. |
| **Déploiement continu** | Chaque version qui passe tous les tests est mise en production automatiquement, sans intervention. | Non réalisé : l'application est une simulation en console, sans environnement de production. |

**Rôle du `Jenkinsfile`.** Il décrit le pipeline sous forme de code (« pipeline as code ») : les étapes, leur ordre et les conditions d'échec. Comme il est dans le dépôt, il est versionné, relu en pull request et identique pour toute l'équipe. Si le serveur Jenkins est perdu, il suffit de recréer le job : le pipeline est conservé dans Git.

**Pourquoi tester avant de déployer.** Un défaut détecté par les tests arrête le pipeline avant la production du livrable : une version défaillante n'est jamais livrée ni déployée. Plus un défaut est détecté tôt, plus il est simple et peu coûteux à corriger, car on sait quel commit l'a introduit. Un build vert ne prouve pas l'absence de bug : il garantit seulement que les vérifications automatisées ont réussi sur ce commit.
