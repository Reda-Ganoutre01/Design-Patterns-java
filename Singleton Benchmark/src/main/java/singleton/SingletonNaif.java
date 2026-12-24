package singleton;

public class SingletonNaif {
    private static SingletonNaif instance;

    private SingletonNaif() {
        Work.slowInit();
    }

    public static SingletonNaif getInstance() {
        if (instance == null) {            // check puis agir : non atomique
            instance = new SingletonNaif();
        }
        return instance;
    }
    static void reset() { 
      instance = null; 
    }
}
