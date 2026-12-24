public class RetryDecorator  extends NotificationDecorator{
    private int maxTentatives;

    public RetryDecorator(Notification notification, int maxTentatives) {
        super(notification);
        this.maxTentatives = maxTentatives;
    }

    @Override
    public boolean envoyer(String message, String destinataire) {
        System.out.println("[RETRY - " + getCanal() + "] Nombre maximum de tentatives : " + maxTentatives);

        int tentative = 0;
        boolean succes = false;

        while (!succes && tentative < maxTentatives) {
            tentative++;
            System.out.println("[RETRY - " + getCanal() + "] Tentative n°" + tentative);
            succes = super.envoyer(message, destinataire);

            if (succes) {
                System.out.println("[RETRY - " + getCanal() + "] Succès de l'envoi à la tentative " + tentative + ".");
            }
        }

        if (!succes) {
            System.out.println("[RETRY - " + getCanal() + "] Échec définitif après " + maxTentatives + " tentative(s).");
        }

        return succes;
    }
}