

public class Compte {
  private  double solde;
  private  EtatCompte etat;
  private final EtatTransitionManager manager;

  public Compte(EtatTransitionManager manager){
    this.manager=manager;
    this.etat=manager.creeEtat(CompteNormal.class);
  }

  public void deposer(double montant) {
    solde = etat.deposer(solde, montant);
    etat = manager.prochainEtat(etat, this);
  }

  public void retirer(double montant) {
    solde = etat.retirer(solde, montant);
    etat = manager.prochainEtat(etat, this);
  }

  public double getSolde() {
    return solde; }

  public String getEtatName() {
    return etat.getClass().getSimpleName(); }
}