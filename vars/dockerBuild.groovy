def call(Map config = [:]){
    def imageName = config.imageName
    def dockerfile = config.dockerfile ?: "Dockerfile"
    def template = config.template
}