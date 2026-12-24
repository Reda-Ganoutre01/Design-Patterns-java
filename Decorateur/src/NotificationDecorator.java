public abstract class NotificationDecorator implements Notification{
    // l'objet décoré
    protected Notification notification;

    public NotificationDecorator(Notification notification){

        this.notification=notification;
    }
    // délégation
    @Override
    public boolean envoyer (String message, String destinataire) {

        System.out.println("[DECORATOR - " + getCanal() + "] Envoi du message : " + message);
        return notification.envoyer(message,destinataire);
    }

    @Override
    public String getCanal() {

        return notification.getCanal();
    }
}
