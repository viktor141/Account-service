pipeline {
    agent any

    environment {
        DOCKERHUB_USERNAME = 'vixtor141'
        IMAGE_NAME         = 'rugid-account-service'
        IMAGE_FULL         = "${DOCKERHUB_USERNAME}/${IMAGE_NAME}"
        DOCKERHUB_CREDS    = 'dockerhub-credentials'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'chmod +x ./gradlew'
                sh './gradlew clean build -x test'
            }
        }

        stage('Test') {
            when {
                anyOf {
                    changeRequest target: 'dev'
                    changeRequest target: 'master'
                    branch 'practice-Redis-vixtor'
                }
            }
            steps {
                sh './gradlew test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/build/test-results/test/*.xml'
                }
            }
        }

        stage('Docker Build') {
            when {
                anyOf {
                    branch 'practice-Redis-vixtor'
                }
            }
            steps {
                script {
                    docker.build("${IMAGE_FULL}:${env.BUILD_NUMBER}")
                    sh "docker tag ${IMAGE_FULL}:${env.BUILD_NUMBER} ${IMAGE_FULL}:latest"
                }
            }
        }

        stage('Docker Push') {
            when {
                anyOf {
                    branch 'practice-Redis-vixtor'
                }
            }
            steps {
                script {
                    docker.withRegistry('https://index.docker.io/v1/', DOCKERHUB_CREDS) {
                        docker.image("${IMAGE_FULL}:${env.BUILD_NUMBER}").push()
                        docker.image("${IMAGE_FULL}:latest").push()
                    }
                }
            }
        }

        stage('Cleanup') {
            when {
                anyOf {
                    branch 'practice-Redis-vixtor'
                }
            }
            steps {
                sh "docker rmi ${IMAGE_FULL}:${env.BUILD_NUMBER} || true"
                sh "docker rmi ${IMAGE_FULL}:latest || true"
            }
        }
    }

    post {
        success {
            echo "Pipeline passed on branch: ${env.BRANCH_NAME}"
        }
        failure {
            echo "Pipeline failed on branch: ${env.BRANCH_NAME}"
        }
        always {
            cleanWs()
        }
    }
}
