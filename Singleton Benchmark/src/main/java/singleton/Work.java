package singleton;

final class Work {
    /** Simule un constructeur coûteux (ressource, I/O...) : élargit la fenêtre de la race condition.
     *  Thread.sleep libère le thread porteur d'un thread virtuel, donc beaucoup de threads
     *  passent le test "instance == null" avant la fin du premier constructeur. */
    static void slowInit() {
        try { Thread.sleep(2); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
