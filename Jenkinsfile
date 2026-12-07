// Basic CI/CD pipeline: build, unit tests with a coverage gate, and the Docker image.
pipeline {
    agent any

    environment {
        IMAGE = "employee-api:${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and test') {
            steps {
                // Compiles, runs the tests and fails if line coverage is below 80 %
                sh './mvnw -B clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        stage('Docker image') {
            steps {
                sh "docker build -t ${IMAGE} ."
            }
        }
    }

    post {
        success {
            echo "Image ${IMAGE} is ready"
        }
    }
}
