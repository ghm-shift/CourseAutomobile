pipeline {
    agent any

    options {
        timeout(time: 10, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    environment {
        LANG = 'C.UTF-8'
        JAR = 'out/course-automobile.jar'
        IMAGE = 'course-automobile'
        CONTENEUR = 'course-automobile-run'
    }

    stages {
        stage('Informations Git') {
            steps {
                sh 'git log -1 --oneline'
            }
        }

        stage('Compilation') {
            steps {
                sh 'rm -rf out/classes'
                sh 'mkdir -p out/classes'
                sh 'javac --release 17 -encoding UTF-8 -d out/classes $(find src/main/java -name "*.java")'
            }
        }

        stage('Tests') {
            steps {
                sh 'chmod +x test.sh'
                sh './test.sh'
            }
        }

        stage('Package') {
            steps {
                sh 'jar --create --file $JAR --main-class ui.Main -C out/classes .'
            }
        }

        stage('Archivage') {
            steps {
                archiveArtifacts artifacts: 'out/*.jar'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE .'
            }
        }

        stage('Docker Run') {
            steps {
                sh 'docker rm -f $CONTENEUR || true'
                sh 'docker run --name $CONTENEUR $IMAGE'
            }
        }

        stage('Vérification') {
            steps {
                sh 'test "$(docker inspect $CONTENEUR --format \'{{.State.ExitCode}}\')" = "0"'
                sh 'docker logs $CONTENEUR | grep -q "Classement"'
            }
        }
    }

    post {
        success { echo 'VALIDATION REUSSIE : compilation, tests, jar et conteneur Docker OK' }
        failure { echo 'VALIDATION ECHOUEE : consulter Console Output' }
    }
}