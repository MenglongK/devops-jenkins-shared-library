@Library("my-shared-lib@main") _
pipeline {
    agent any

    environment{
        IMAGE_NAME="jenkins-react"
        CONT_NAME="react-cont"
        VERSION="1.0.${env.BUILD_NUMBER}"
        FULL_IMAGE="${IMAGE_NAME}:${VERSION}"
    }

    stages {
        stage('Checkout') {
            steps {
                git "https://github.com/MenglongK/reactjs-devop8-template.git"
            }
        }
        // Code Scan 
        // Scan Report .... 
        stage("Check Code Quality in Sonarqube "){
            when{
                expression{
                    false
                }
            }
            environment{
                    scannerHome = tool 'sonar-scanner'
            }
            steps{
                script{
                    def key = "reactjs-project"
                    sonarScanV2(
                    key: "$key",
                    command: "${scannerHome}/bin/sonar-scanner \
                    -Dsonar.projectKey=${key} "
                    )
                }
            }
        }
        // QG quality for gate 
        stage("Wait for QG"){
            when{
                expression{
                    false
                }
            }
            steps{
                script{
                    
                    def qg = waitForQualityGate()
                    if (qg.status != 'OK') {
                        error "Pipeline aborted due to quality gate failure: ${qg.status}"
                    }else{
                        echo "Quality Gate is Passed !! "
                    }
                
                }
            }
        }
        stage('Build'){
            steps{
                script{
                    def imageName = dockerBuild(
                        imageName: "${IMAGE_NAME}",
                        dockerfile: "demo.Dockerfile",
                        template: "react.Dockerfile"
                    )
                }
            }
        }
        stage('Push image'){
            when{
                expression{false}
            }
            steps{
                withCredentials([usernamePassword(credentialsId: 'DH_CREDENTIAL', passwordVariable: 'PASS', usernameVariable: 'NAME')]) {
            sh """
            docker login -u ${NAME} -p ${PASS}
            docker tag ${FULL_IMAGE} ${NAME}/${FULL_IMAGE}
            docker push ${NAME}/${FULL_IMAGE}
            """
            }
            }
        }
        stage('Deploy'){
            when{
                expression{false}
            }
            steps{
                sh """
                docker rm -f ${CONT_NAME} || true
                docker run -dp 3000:80 --name ${CONT_NAME} ${FULL_IMAGE}
                """
            }
        }
    }
}