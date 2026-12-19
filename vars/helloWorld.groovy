import utils.message.Constant;
def call(){
    sh """
    echo "Telegram message is: ${Constant.TELEGRAM_MESSAGE}" 
    echo "Email message is: ${Constant.EMAIL_MESSAGE}"
    whoami
    curl ifconfig.me
    echo "Welcome to jenkins shared library"   
    """
}