// SOFT 410 Team C - E-Commerce3 build pipeline (T8)
// One pipeline: checkout -> build -> test -> coverage -> publish reports.
// Works on a Linux or Windows Jenkins agent. Needs JDK 17-24 on the agent
// (Gradle 8.14.3 does not run on JDK 25+).
//
// Plugins used: Pipeline, Git, JUnit, JaCoCo, HTML Publisher.

pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 20, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                runGradle 'clean compileJava compileTestJava'
            }
        }

        stage('Test') {
            steps {
                runGradle 'test'
            }
            post {
                always {
                    junit testResults: 'build/test-results/test/*.xml', allowEmptyResults: false
                }
            }
        }

        stage('Coverage') {
            steps {
                runGradle 'jacocoTestReport'
            }
            post {
                always {
                    jacoco execPattern: 'build/jacoco/*.exec',
                           classPattern: 'build/classes/java/main',
                           sourcePattern: 'src/main/java'
                }
            }
        }

        stage('Package') {
            steps {
                runGradle 'jar'
            }
        }
    }

    post {
        always {
            publishHTML(target: [
                reportName : 'JUnit Test Report',
                reportDir  : 'build/reports/tests/test',
                reportFiles: 'index.html',
                keepAll    : true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])
            publishHTML(target: [
                reportName : 'JaCoCo Coverage Report',
                reportDir  : 'build/reports/jacoco/test/html',
                reportFiles: 'index.html',
                keepAll    : true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])
            archiveArtifacts artifacts: 'build/libs/*.jar, build/reports/**', allowEmptyArchive: true
        }
        success { echo 'Build, tests and reports all passed.' }
        failure { echo 'Pipeline failed - open the JUnit Test Report to see which test broke.' }
    }
}

// Runs the Gradle wrapper with the right shell for the agent's OS.
def runGradle(String tasks) {
    if (isUnix()) {
        sh "chmod +x gradlew && ./gradlew ${tasks} --no-daemon"
    } else {
        bat "gradlew.bat ${tasks} --no-daemon"
    }
}
