// Jenkins declarative pipeline - Selenium E2 Day 4
// New Item > Pipeline > "Pipeline script from SCM" (Git repo URL) > Script Path: Jenkinsfile
// Plugins needed: Pipeline, Git, JUnit, HTML Publisher
// Global Tool Configuration: add JDK named "JDK17" and Maven named "Maven3" (or remove the tools block
// if java and mvn are already on the agent PATH).
pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    parameters {
        choice(name: 'ENV', choices: ['qa', 'uat'], description: 'Environment (config/<env>.properties)')
        choice(name: 'BROWSER', choices: ['chrome', 'edge', 'firefox'], description: 'Browser (remote runs API tests only)')
        string(name: 'TAGS', defaultValue: '@api', description: 'Cucumber tags - remote default @api (API only, no UI tests)')
    }

    triggers {
        cron('H 2 * * 1-5')      // nightly regression, Mon-Fri ~2 AM
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build') {
            steps {
                script { runCmd 'mvn -B clean test-compile' }
            }
        }
        stage('Test') {
            steps {
                // failure.ignore=true -> Maven does not stop the pipeline; the JUnit step marks the build UNSTABLE
                // Remote runs API tests ONLY (default tag @api) - no UI tests on remote runners
                script {
                    runCmd "mvn -B test -Denv=${params.ENV} -Dbrowser=${params.BROWSER} -Dsuite=testng.xml " +
                        "-Dheadless=true -Ddemo.delay=0 -Dmaven.test.failure.ignore=true " +
                        "\"-Dcucumber.filter.tags=${params.TAGS}\""
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            publishHTML(target: [reportDir: 'reports', reportFiles: 'ExtentReport.html',
                                 reportName: 'Extent Report', keepAll: true, alwaysLinkToLastBuild: true,
                                 allowMissing: true])
            publishHTML(target: [reportDir: 'target/cucumber-reports', reportFiles: 'cucumber.html',
                                 reportName: 'Cucumber Report', keepAll: true, alwaysLinkToLastBuild: true,
                                 allowMissing: true])
            archiveArtifacts artifacts: 'reports/**, logs/**, target/cucumber-reports/**', allowEmptyArchive: true
        }
        success  { echo 'All tests passed' }
        unstable { echo 'Some tests failed - open Extent Report' }
        failure  { echo 'Build failed - check console output' }
    }
}

// Windows agent -> bat, Linux/Mac agent -> sh
def runCmd(String cmd) {
    if (isUnix()) { sh cmd } else { bat cmd }
}
