public class Main {
    public static void main(String[] args) {
        Notification notification =
                new RetryDecorator(
                    new ChiffrementDecorator(
                            new EmailNotification(),
                            new Base64Chiffreur()
                    ),
                3
        );

        boolean resultat = notification.envoyer(
                "Bonjour je Suis Reda",
                "reda@gmail.com"
        );

        System.out.println("Résultat final (" + notification.getCanal() + ") : " +
                (resultat ? "Envoyé" : "Non envoyé"));
    }
}