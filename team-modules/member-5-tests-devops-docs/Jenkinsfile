pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    environment {
        APP_NAME          = 'carbon-footprint-platform'
        SONAR_HOST_URL    = 'http://localhost:9000'
        ARTIFACTORY_ID    = 'artifactory-server'
        ARTIFACTORY_REPO  = 'libs-release-local/com/team15/carbon-footprint-platform'
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
    }

    stages {
        stage('Checkout from Git') {
            steps {
                echo 'Checking out source code from Git repository...'
                checkout scm
            }
        }

        stage('Build & Unit Test') {
            steps {
                echo 'Running Maven build, JUnit 5 tests, and JaCoCo coverage report...'
                sh 'mvn clean test jacoco:report'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    jacoco(
                        execPattern: 'target/jacoco.exec',
                        classPattern: 'target/classes',
                        sourcePattern: 'src/main/java',
                        exclusionPattern: '**/*Application.class'
                    )
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Executing SonarQube static code analysis and quality gate check...'
                withSonarQubeEnv('SonarQubeServer') {
                    sh """
                        mvn sonar:sonar \
                          -Dsonar.projectKey=carbon-footprint-platform \
                          -Dsonar.host.url=${SONAR_HOST_URL} \
                          -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                    """
                }
            }
        }

        stage('Package Application') {
            steps {
                echo 'Packaging Spring Boot executable JAR...'
                sh 'mvn package -DskipTests'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Publish Artifact to Artifactory') {
            steps {
                echo 'Publishing packaged JAR artifact to JFrog Artifactory...'
                script {
                    def uploadSpec = """{
                        "files": [
                            {
                                "pattern": "target/carbon-footprint-platform.jar",
                                "target": "${ARTIFACTORY_REPO}/${BUILD_NUMBER}/"
                            }
                        ]
                    }"""
                    rtUpload(
                        serverId: "${ARTIFACTORY_ID}",
                        spec: uploadSpec
                    )
                }
            }
        }
    }

    post {
        success {
            echo "Pipeline completed successfully for ${env.APP_NAME} (Build #${env.BUILD_NUMBER})."
        }
        failure {
            echo "Pipeline failed for ${env.APP_NAME} (Build #${env.BUILD_NUMBER}). Please review test or SonarQube logs."
        }
    }
}
