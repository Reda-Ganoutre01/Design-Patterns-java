import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class EtatTransitionManager  {
 
  private static class Transition {
    final Class <? extends EtatCompte > cible;  
    final Predicate<Compte> condition; 
    
    Transition(Class<? extends EtatCompte> cible,Predicate<Compte> condition){
      this.cible=cible;
      this.condition=condition;
    }
  }

  private final Map<Class<? extends EtatCompte>,
      List<Transition> > transitions;

  private final Map<Class <? extends  EtatCompte>,EtatCompte > instances = new ConcurrentHashMap<>();

  private EtatTransitionManager(Map<Class<? extends EtatCompte>, List<Transition>> transitions) {
    this.transitions = new ConcurrentHashMap<>(transitions);
  }
  public EtatCompte creeEtat(Class<? extends EtatCompte> type){
    return instances.
            computeIfAbsent(type,t -> {
              try{
                return t.getDeclaredConstructor().newInstance();
              } catch (Exception e) {
                throw new IllegalStateException("Impossible de créer une instance de " + t.getName(), e);
              }
            });

  }

  public EtatCompte prochainEtat(EtatCompte courant, Compte compte) {
   return transitions
           .getOrDefault(courant.getClass(), Collections.emptyList())
           .stream()
           .filter(t -> t.condition.test(compte))
           .findFirst()
           .map(t -> creeEtat(t.cible))
           .orElse(courant);
  }



  public static class Builder {
      private final Map<Class <? extends EtatCompte>,List<Transition> >
              transitions = new HashMap<>();

      public Builder addTransition(Class<? extends EtatCompte> depuis,
                                   Class<? extends EtatCompte> vers,
                                   Predicate<Compte> condition) {
        transitions.computeIfAbsent(depuis, k -> new ArrayList<>())
                .add(new Transition(vers, condition));
        return this;
      }

      public EtatTransitionManager build (){
        return new EtatTransitionManager(transitions);
      }
  }
  

}
