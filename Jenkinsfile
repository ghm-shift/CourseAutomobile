pipeline {
    agent any

    options {
        timeout(time: 10, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    triggers {
        // Interroge GitHub environ toutes les 5 minutes et lance un build s'il y a un nouveau commit
        pollSCM('H/5 * * * *')
    }

    environment {
        LANG = 'C.UTF-8'
        JAR = 'out/course-automobile.jar'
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
                sh 'javac -encoding UTF-8 -d out/classes $(find src/main/java -name "*.java")'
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
    }

    post {
        success { echo 'VALIDATION REUSSIE : compilation, tests et jar OK' }
        failure { echo 'VALIDATION ECHOUEE : consulter Console Output' }
    }
}
