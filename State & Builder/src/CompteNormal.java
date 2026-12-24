public class CompteNormal implements EtatCompte{
  @Override 
  public double deposer ( double solde,double montant){
    return solde+montant;
  }
   @Override 
  public double retirer ( double solde,double montant){
    return solde - montant; 
  }

}
