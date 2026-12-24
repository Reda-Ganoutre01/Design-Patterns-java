public interface Notification {

    boolean envoyer(String message,String destinataire);
    String getCanal();
}
