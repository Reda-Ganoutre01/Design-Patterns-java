public class EmailNotification implements Notification{
    @Override
    public boolean envoyer(String message, String destinataire) {
        System.out.println("Email Destinataire: " + destinataire + " Message: " + message);

        // 5 % de chances d'échec
        double valeur= Math.random();
        if ( valeur < 0.5){
            System.out.println( "Email Erreur : Serveur SMTP indisponible");
            return false;
        }
        return true;
    }

    @Override
    public String getCanal() {
        return "Email";
    }
}