
pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    options {
        disableConcurrentBuilds()
    }

    parameters {
        booleanParam(name: 'FULL_PIPELINE', defaultValue: false,
            description: 'Also run the Docker Hub push and the plain Docker deployment')
    }

    stages {
        stage('Git Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/alaeddineturki/DevOps-AppGestionDesProjets.git'
            }
        }

        stage('Maven Build and Tests') {
            steps {
                dir('backend') {
                    sh 'MAVEN_OPTS=-Xmx384m mvn -B clean package'
                }
            }
        }

        stage('Check SonarQube') {
            steps {
                script {
                    env.SONAR_UP = sh(returnStatus: true,
                        script: 'curl -fsS -m 15 http://192.168.33.10:9000/api/system/status | grep -q UP') == 0 ? 'true' : 'false'
                    if (env.SONAR_UP == 'false') {
                        unstable('SonarQube is not running: analysis and quality gate skipped')
                    }
                }
            }
        }

        stage('SonarQube Analysis') {
            when { expression { env.SONAR_UP == 'true' } }
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.3.0.6276:sonar \
                            -Dsonar.projectKey=DevOps-AppGestionDesProjets
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            when { expression { env.SONAR_UP == 'true' } }
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build') {
            when { expression { params.FULL_PIPELINE } }
            steps {
                sh 'docker build -t backend-app:latest ./backend'
            }
        }

        stage('Docker Push') {
            when { expression { params.FULL_PIPELINE } }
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

        stage('Deploy to Kubernetes') {
            steps {
                sh 'sh k8s/deploy-backend.sh "$BUILD_NUMBER"'
            }
        }

        stage('Docker Deploy') {
            when { expression { params.FULL_PIPELINE } }
            steps {
                sh '''
                    docker network create atelier4-net || true

                    if ! docker inspect mysql >/dev/null 2>&1; then
                        docker run -d \
                            --name mysql \
                            --network atelier4-net \
                            -e MYSQL_ROOT_PASSWORD=root \
                            -e MYSQL_DATABASE=test_db \
                            mysql:8.0
                    else
                        docker start mysql || true
                        docker network connect atelier4-net mysql 2>/dev/null || true
                    fi

                    for i in $(seq 1 30); do
                        if docker exec mysql mysqladmin ping -h 127.0.0.1 -uroot -proot --silent; then
                            break
                        fi
                        sleep 5
                    done

                    docker rm -f backend-app || true
                    docker pull alaturki/backend-app:latest

                    docker run -d \
                        --name backend-app \
                        --network atelier4-net \
                        -p 8083:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        alaturki/backend-app:latest

                    sleep 15
                    docker ps
                    docker logs --tail 30 backend-app
                '''
            }
        }
    }

    post {
        always {
            junit 'backend/target/surefire-reports/*.xml'
        }
        success {
            echo 'SUCCESS: Pipeline completed!'
        }
        failure {
            echo 'PIPELINE FAILED - Check Console Output.'
        }
    }
}

