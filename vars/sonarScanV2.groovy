def call(Map config = [:]){
        def key=config.key
        def command=config.command
        if(!key || !command){
        error "Sonarqube need project key and command to work!"
        }
        script{
            def scannerHome = tool 'sonar-scanner' 
            withSonarQubeEnv(credentialsId: 'SONAR-TOKEN', installationName: 'sonar-scanner') {    
            script{
                    sh """
                        ${command}
                     """
                }
            }
    }
}