#!/bin/sh
# Compile l'application et les tests, puis lance chaque classe de test (*Test.java).
# Chaque classe de test est un programme Java qui renvoie un code de sortie non nul en cas d'échec.
# Le script renvoie 1 si la compilation ou au moins un test échoue : Jenkins passe alors au rouge.
# Utilisé à l'identique en local (./test.sh) et par Jenkins.

rm -rf out/test
mkdir -p out/test

javac -encoding UTF-8 -d out/test $(find src/main/java -name "*.java") || exit 1

if [ ! -d src/test/java ] || [ -z "$(find src/test/java -name '*Test.java')" ]; then
    echo "Aucun test pour l'instant."
    exit 0
fi

javac -encoding UTF-8 -d out/test -cp out/test $(find src/test/java -name "*.java") || exit 1

echecs=0
for fichier in $(find src/test/java -name "*Test.java" | sort); do
    classe=$(echo "$fichier" | sed -e 's|^src/test/java/||' -e 's|\.java$||' -e 's|/|.|g')
    echo "== $classe"
    if ! java -cp out/test "$classe"; then
        echo "ECHEC : $classe"
        echecs=$((echecs + 1))
    fi
done

if [ "$echecs" -ne 0 ]; then
    echo "$echecs classe(s) de test en échec."
    exit 1
fi
echo "Tous les tests sont passés."
