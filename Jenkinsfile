pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/alaeddineturki/DevOps-AppGestionDesProjets.git'
            }
        }

        stage('Build and Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t backend-app:latest ./backend'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_TOKEN'
                )]) {
                    sh '''
                        echo "$DOCKER_TOKEN" | docker login -u "$DOCKER_USER" --password-stdin
                        docker tag backend-app:latest "$DOCKER_USER/backend-app:latest"
                        docker push "$DOCKER_USER/backend-app:latest"
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network create atelier4-net || true
                    docker rm -f mysql || true
                    docker run -d \
                        --name mysql \
                        --network atelier4-net \
                        -e MYSQL_ROOT_PASSWORD=root \
                        -e MYSQL_DATABASE=test_db \
                        mysql:8.0

                    sleep 25
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_TOKEN'
                )]) {
                    sh '''
                        docker rm -f backend-app || true
                        docker rm -f gestion-backend || true

                        docker pull "$DOCKER_USER/backend-app:latest"

                        docker run -d \
                            --name backend-app \
                            --network atelier4-net \
                            -p 8083:8080 \
                            -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                            -e SPRING_DATASOURCE_USERNAME=root \
                            -e SPRING_DATASOURCE_PASSWORD=root \
                            "$DOCKER_USER/backend-app:latest"
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    sleep 15
                    docker ps
                    docker logs backend-app
                '''
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: CD deployment completed!'
        }
        failure {
            echo 'CD PIPELINE FAILED - Check Console Output.'
        }
    }
}
