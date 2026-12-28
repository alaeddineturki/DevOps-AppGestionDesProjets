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

    environment {
        IMAGE = "alaturki/backend-app:${BUILD_NUMBER}"
        MAVEN_OPTS = '-Xmx256m'
    }

    stages {
        stage('Git') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/alaeddineturki/DevOps-AppGestionDesProjets.git'
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean package'
                }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            curl -fsS -m 20 -o /dev/null "$SONAR_HOST_URL/api/system/status" || { echo "SonarQube is not running: docker start sonarqube"; exit 1; }
                            SONAR_SCANNER_JAVA_OPTS=-Xmx384m mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.3.0.6276:sonar \
                                -Dsonar.projectKey=DevOps-AppGestionDesProjets
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    rm -rf k8s/build && mkdir k8s/build
                    cp backend/target/backend-*.jar k8s/build/app.jar
                    docker build -t "$IMAGE" -t alaturki/backend-app:latest -f k8s/Dockerfile.backend k8s/build
                '''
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
                        docker push "$IMAGE"
                        docker push alaturki/backend-app:latest
                        docker logout
                    '''
                }
            }
        }

        stage('Deploiement MySQL') {
            steps {
                sh 'sh k8s/deploy-mysql.sh'
            }
        }

        stage('Deploiement backend-app') {
            steps {
                sh 'sh k8s/deploy-backend.sh "$IMAGE"'
            }
        }

        stage('Deploiement frontend') {
            steps {
                sh 'sh k8s/deploy-frontend.sh'
            }
        }

        stage('Verification') {
            steps {
                sh 'sh k8s/verify.sh "$IMAGE"'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
        }
        success {
            echo 'SUCCESS: Pipeline completed!'
        }
        failure {
            echo 'PIPELINE FAILED - Check Console Output.'
        }
    }
}
