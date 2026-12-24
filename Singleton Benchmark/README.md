# TP : Pattern Singleton et Thread-Safety en Java

Ce fichier contient tout : exécution du projet, explication du TP, résolution pas à pas, résultats et points à retenir pour le compte rendu.

---

## 1. Exécuter le projet

**Prérequis :** JDK 21 ou supérieur (Virtual Threads). Vérifier : `java -version` et `javac -version`.

| Méthode | Commande |
|---|---|
| Mac / Linux | `./run.sh` (si "permission denied" : `chmod +x run.sh`) |
| Windows / tout système | `javac -encoding UTF-8 -d out src/main/java/singleton/*.java` puis `java -cp out singleton.TestSingleton` |
| Maven | `mvn compile exec:java` |
| IDE (IntelliJ, VS Code) | ouvrir le dossier, puis Run sur la méthode `main` de `TestSingleton` |

### Structure (`src/main/java/singleton`)

| Fichier | Rôle |
|---|---|
| `SingletonNaif` | Version simple, **non thread-safe** (check-then-act) |
| `SingletonEager` | Initialisation anticipée (`static final`) |
| `SingletonSynchronized` | `getInstance()` synchronisée |
| `SingletonDCL` | Double-Checked Locking avec `volatile` |
| `SingletonBillPugh` | Holder (initialisation à la demande) |
| `Work` | `slowInit()` : constructeur lent simulé (2 ms) pour rendre la race condition observable |
| `TestSingleton` | Programme de test : 1000 threads virtuels, 5 répétitions, temps, instances distinctes |

---

## 2. Comprendre le TP

### L'idée générale
Le TP fait voir un bug de concurrence que l'on ne voit presque jamais à l'œil nu : la **race condition**, la même que celle du cours (compteur qui passe de 10 à 11 au lieu de 12), mais ici dans le pattern **Singleton**.

### Le Singleton
Il garantit qu'une classe n'a qu'**une seule instance** dans tout le programme, accessible par `getInstance()`. Avec un seul thread, aucun souci. Avec plusieurs threads, le code suivant n'est pas atomique :

```java
if (instance == null) {          // 1. lecture
    instance = new Singleton();  // 2. création + écriture
}
```

Le thread A lit `null`. Avant qu'il écrive, le thread B lit aussi `null`. Les deux créent un objet : le Singleton est cassé.

### Ce que demande le sujet
- **Partie 1** : écrire 5 implémentations (Naïf, Eager, Synchronized, DCL, Bill Pugh).
- **Partie 2** : un programme de test qui lance 1000 threads virtuels simultanément, chacun appelle `getInstance()`, collecte les instances, compte les instances distinctes (`System.identityHashCode()`), répète au moins 5 fois et mesure le temps.
- **Résultat attendu** : voir plusieurs instances distinctes pour les versions non sûres.

### Ce que le TP veut vous faire constater
- Singleton correct : **1** instance distincte.
- Plus de 1 : il est cassé (non thread-safe).
- Les temps montrent le **coût de la sécurité**.

---

## 3. Résolution pas à pas

Tous les fichiers sont dans le même package (`singleton`).

### Étape 0 : le problème
Un thread est une unité d'exécution ; plusieurs threads partagent la même mémoire. `compteur = compteur + 1` se fait en 3 temps (lecture, calcul, écriture) : un autre thread peut s'intercaler. Le but du TP : **provoquer ce bug, puis le corriger de 4 façons**.

### Étape 1 : Singleton naïf (`SingletonNaif`)

```java
public class SingletonNaif {
    private static SingletonNaif instance;           // vide au départ

    private SingletonNaif() { }                      // constructeur privé

    public static SingletonNaif getInstance() {
        if (instance == null) {
            instance = new SingletonNaif();
        }
        return instance;
    }
}
```

Les 3 ingrédients de **tout** Singleton :
1. un attribut `static` qui contient l'instance ;
2. un constructeur `private` (personne ne peut faire `new`) ;
3. une méthode `static getInstance()`.

Ce code est **faux** avec plusieurs threads : c'est voulu, c'est le point de comparaison.

### Étape 2 : Eager (`SingletonEager`)

```java
public class SingletonEager {
    private static final SingletonEager INSTANCE = new SingletonEager();
    private SingletonEager() { }
    public static SingletonEager getInstance() { return INSTANCE; }
}
```

L'objet est créé **une seule fois, au chargement de la classe**, protégé par la JVM : pas de course. Défaut : créé même si personne ne l'utilise.

### Étape 3 : Synchronized (`SingletonSynchronized`)

```java
public static synchronized SingletonSynchronized getInstance() {
    if (instance == null) instance = new SingletonSynchronized();
    return instance;
}
```

`synchronized` crée une **section critique** (un seul thread à la fois). Le thread B attend la fin de A, puis voit `instance != null`. Correct, mais **chaque appel** prend le verrou, donc plus lent.

### Étape 4 : Double-Checked Locking (`SingletonDCL`)

```java
private static volatile SingletonDCL instance;       // volatile : OBLIGATOIRE

public static SingletonDCL getInstance() {
    if (instance == null) {                          // test 1 : sans verrou (rapide)
        synchronized (SingletonDCL.class) {
            if (instance == null) {                  // test 2 : avec verrou (sûr)
                instance = new SingletonDCL();
            }
        }
    }
    return instance;
}
```

- **Test 1** : évite le verrou une fois l'instance créée.
- **Test 2** : nécessaire, car deux threads peuvent passer le test 1 ; sans lui, le second recréerait l'objet.
- **`volatile`** : notion de **visibilité** du cours. Sans lui, un thread peut voir la référence avant que l'objet soit entièrement construit (réordonnancement) et utiliser un objet à moitié initialisé.

### Étape 5 : Bill Pugh (`SingletonBillPugh`)

```java
public class SingletonBillPugh {
    private SingletonBillPugh() { }

    private static class Holder {
        static final SingletonBillPugh INSTANCE = new SingletonBillPugh();
    }

    public static SingletonBillPugh getInstance() { return Holder.INSTANCE; }
}
```

`Holder` n'est chargée qu'au **premier appel** de `getInstance()` : création paresseuse, garantie sûre par la JVM, sans verrou. Souvent considérée comme la meilleure solution.

### Étape 6 : le programme de test (`TestSingleton`)

**Lancer 1000 threads virtuels, appeler `getInstance()`, collecter les identifiants :**

```java
Set<Integer> ids = ConcurrentHashMap.newKeySet();   // Set thread-safe, sans doublons
List<Thread> threads = new ArrayList<>();

for (int i = 0; i < 1000; i++) {
    threads.add(Thread.ofVirtual().start(() -> {
        ids.add(System.identityHashCode(SingletonNaif.getInstance()));
    }));
}
for (Thread t : threads) t.join();                  // attendre la fin de tous

System.out.println(ids.size());                     // nombre d'instances distinctes
```

- `Thread.ofVirtual().start(...)` : thread virtuel (Java 21), proche de `ofPlatform()` vu en cours.
- `System.identityHashCode(obj)` : nombre propre à l'objet ; deux objets différents ont (presque toujours) deux valeurs différentes.
- Le `Set` supprime les doublons : `ids.size()` = nombre d'instances distinctes. Il doit être **thread-safe**, sinon vous auriez vous-même une race condition.

**Tester les 5 variantes sans copier 5 fois le code** : passer `getInstance` en paramètre avec un `Supplier` :

```java
static int run(Supplier<Object> getter) throws Exception { ... ids.add(System.identityHashCode(getter.get())); ... }

run(SingletonNaif::getInstance);
run(SingletonEager::getInstance);
// etc.
```

**Départ simultané.** Si les threads sont lancés un par un, le premier a déjà fini avant le suivant : plus de course. On les bloque donc sur un `CountDownLatch`, puis on le libère d'un coup :

```java
CountDownLatch depart = new CountDownLatch(1);
// dans chaque thread : depart.await(); puis l'appel à getInstance()
// après avoir lancé les 1000 threads : depart.countDown();
```

**Répéter 5 fois et mesurer le temps :**

```java
for (int r = 0; r < 5; r++) {
    reset();                                       // voir ci-dessous
    long t0 = System.nanoTime();
    int n = run(getter);
    long ms = (System.nanoTime() - t0) / 1_000_000;
    System.out.println("Run " + r + " : " + n + " instance(s), " + ms + " ms");
}
```

**Le `reset()`.** Pour que chaque répétition soit une vraie nouvelle course, remettre `instance = null` dans les classes paresseuses (Naïf, Synchronized, DCL) via une méthode `static void reset()`. Eager et Bill Pugh ne peuvent pas être réinitialisés (instance créée une seule fois par la JVM) : leurs répétitions mesurent surtout le coût d'accès.

### Étape 7 : rendre le bug visible
Avec un constructeur instantané, les threads passent le test `null` trop vite pour se chevaucher et le Naïf donne souvent 1 instance. Il faut **ralentir le constructeur** :

```java
private SingletonNaif() {
    try { Thread.sleep(2); } catch (InterruptedException e) { }
}
```

Pendant le `sleep`, le thread virtuel se met en pause et libère son thread porteur : des centaines d'autres threads passent le `if (instance == null)` avant la fin du premier constructeur. Mettre ce délai dans les constructeurs du Naïf, du Synchronized et du DCL (pas dans Eager ni Bill Pugh). Le projet le fait avec `Work.slowInit()`.

### Étape 8 : lire les résultats

| Variante | Instances | Pourquoi |
|---|---|---|
| Naïf | beaucoup (100 à 1000) | `if` non atomique : race condition |
| Eager | 1 | créé au chargement de la classe |
| Synchronized | 1 | verrou à chaque appel |
| DCL | 1 | double test + `volatile` |
| Bill Pugh | 1 | chargement paresseux garanti par la JVM |

Temps : le Naïf est plus lent ici car il crée des centaines d'objets (avec le délai). Bill Pugh et Eager sont les plus rapides (aucun verrou). Synchronized et DCL sont un peu plus lents (verrou).

---

## 4. Résultats observés (JDK 21, machine 2 cœurs)

| Variante | Instances distinctes (5 runs) | Temps moyen |
|---|---|---|
| Naïf | 146 à 1000 selon le run | ~10-15 ms |
| Eager | 1 à chaque run | ~2,5 ms |
| Synchronized | 1 à chaque run | ~4 ms |
| DCL | 1 à chaque run | ~4,5 ms |
| Bill Pugh | 1 à chaque run | ~1,3 à 2,3 ms |

Vos chiffres exacts seront différents (CPU, ordonnanceur Java). Ce qui doit rester vrai : le Naïf > 1 instance, les 4 autres = 1.

---

## 5. À retenir pour le compte rendu / l'oral

1. **Pourquoi le Naïf échoue** : `if (instance == null)` puis `new` n'est pas atomique (race condition).
2. **Pourquoi `synchronized` corrige** : section critique ; coût : verrou à chaque appel.
3. **Pourquoi DCL a deux tests et `volatile`** : éviter le verrou après création, éviter la double création, et garantir la visibilité d'un objet entièrement construit.
4. **Pourquoi Bill Pugh est sûr sans verrou** : l'initialisation d'une classe par la JVM est thread-safe et paresseuse.
5. **Pourquoi un délai dans le constructeur** : la race condition existe toujours sans lui, mais la fenêtre est trop courte pour la voir ; elle peut rester invisible, ce qui rend ces bugs dangereux.
6. **Expériences à tenter** : supprimer `Thread.sleep(2)` dans `Work.java` (le Naïf montre souvent 1 instance) ; retirer `volatile` de `SingletonDCL` (en théorie incorrect, très difficile à reproduire sur x86).
