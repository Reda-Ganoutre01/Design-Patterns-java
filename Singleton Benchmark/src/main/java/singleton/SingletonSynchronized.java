package singleton;

public class SingletonSynchronized {
    private static SingletonSynchronized instance;

    private SingletonSynchronized() { 
        Work.slowInit(); }

    public static synchronized SingletonSynchronized getInstance() {
        if (instance == null) instance = new SingletonSynchronized();
        return instance;
    }
    static synchronized void reset() { 
      instance = null; }
}
