public class Warehouse {
  private final int stock;
  private final int employees;

  public Warehouse(int stock,int employees){
    this.stock=stock;
    this.employees=employees;
  }

  public int getStock(){
    return this.stock;
  }

  // genere la représentation d'un entrepôt
  public String report(String prefix, int index) {
    return prefix + "e" + index + ":" + stock + "-" + employees;
  }
}
