package singleton;

public class SingletonDCL {
    // volatile : indispensable, sinon un thread peut voir une référence
    // publiée avant la fin de la construction (réordonnancement)
    private static volatile SingletonDCL instance;

    private SingletonDCL() { 
      Work.slowInit(); }

    public static SingletonDCL getInstance() {
        if (instance == null) {                      // 1er test, sans verrou
            synchronized (SingletonDCL.class) {
                if (instance == null) {              // 2e test, sous verrou
                    instance = new SingletonDCL();
                }
            }
        }
        return instance;
    }

    static void reset() { 
      synchronized (SingletonDCL.class) { 
        instance = null; } }
}
