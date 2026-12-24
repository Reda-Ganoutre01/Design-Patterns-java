package singleton;

public class SingletonEager {

    private static final SingletonEager INSTANCE = new SingletonEager();


    private SingletonEager() { }

    public static SingletonEager getInstance() { 
      return INSTANCE; }
    static void reset() {
      }
}
