public class SMSNotification  implements  Notification{

    @Override
    public boolean envoyer (String message , String destinataire) {
        System.out.println("Destinataire SMS: " + destinataire + " Message: " + message);
        double valeur = Math.random();
        if (valeur < 0.5) {
            System.out.println("SMS Erreur : Serveur SMS indisponible");
            return false;
        }
        return true;
    }
    @Override
    public  String getCanal() {
        return "SMS";

    }
}
