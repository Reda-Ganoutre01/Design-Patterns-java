package singleton;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

public class TestSingleton {
    static final int THREADS = 1000;
    static final int RUNS = 5;

    record Variant(String nom, Supplier<Object> getter, Runnable reset) {}

    public static void main(String[] args) throws Exception {
        List<Variant> variants = List.of(
            new Variant("Naif",         SingletonNaif::getInstance,         SingletonNaif::reset),
            new Variant("Eager",        SingletonEager::getInstance,        SingletonEager::reset),
            new Variant("Synchronized", SingletonSynchronized::getInstance, SingletonSynchronized::reset),
            new Variant("DCL",          SingletonDCL::getInstance,          SingletonDCL::reset),
            new Variant("Bill Pugh",    SingletonBillPugh::getInstance,     SingletonBillPugh::reset));

        // Échauffement JIT (hors mesure)
        for (Variant v : variants) run(v);

        System.out.printf("%d threads virtuels, %d répétitions par variante%n%n", THREADS, RUNS);
        System.out.printf("%-14s %-34s %-14s%n", "Variante", "Instances distinctes (par run)", "Temps moyen");
        for (Variant v : variants) {
            int[] counts = new int[RUNS];
            long total = 0;
            for (int r = 0; r < RUNS; r++) {
                v.reset().run();
                long t0 = System.nanoTime();
                counts[r] = run(v);
                total += System.nanoTime() - t0;
            }
            System.out.printf("%-14s %-34s %.2f ms%n", v.nom(), Arrays.toString(counts), total / RUNS / 1e6);
        }
    }

    /** Lance 1000 threads virtuels, renvoie le nombre d'instances distinctes. */
    static int run(Variant v) throws Exception {
        v.reset().run();
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        CountDownLatch depart = new CountDownLatch(1);
        List<Thread> ts = new ArrayList<>(THREADS);
        for (int i = 0; i < THREADS; i++) {
            ts.add(Thread.ofVirtual().start(() -> {
                try { depart.await(); } catch (InterruptedException e) { return; }
                ids.add(System.identityHashCode(v.getter().get()));
            }));
        }
        depart.countDown();               // top départ simultané
        for (Thread t : ts) t.join();
        return ids.size();
    }
}
