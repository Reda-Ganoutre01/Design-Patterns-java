package singleton;

public class SingletonBillPugh {


    private SingletonBillPugh() { }
    // La classe Holder n'est chargée (et INSTANCE créée) qu'au 1er appel
    
    private static class Holder {
        static final SingletonBillPugh INSTANCE = new SingletonBillPugh();
    }
    public static SingletonBillPugh getInstance() { 
      return Holder.INSTANCE; }
    static void reset() { /* impossible : initialisation de classe unique */ }
}
