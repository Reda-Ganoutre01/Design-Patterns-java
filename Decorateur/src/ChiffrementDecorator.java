
public class ChiffrementDecorator extends NotificationDecorator {

    // le composant à décorer
    private Chiffreur chiffreur;
    public ChiffrementDecorator(Notification notification,
                                Chiffreur chiffreur) {
        super(notification);
        this.chiffreur=chiffreur;
    }

    @Override
    public boolean envoyer (String message , String destinataire) {
        // 1. chiffrer AVANT
        String messageChiffre=chiffreur.chiffrer(message);
        // envoyer le chiffre
        return super.envoyer(messageChiffre,destinataire);
    }
}
