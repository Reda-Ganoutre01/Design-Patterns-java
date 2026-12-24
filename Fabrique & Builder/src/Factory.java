import java.util.List;
import java.util.ArrayList;

public class Factory {
  private final String country;
  private final List<Warehouse> warehouses;

  public Factory(String country, String... values) {
    if (values.length == 0 || values.length % 2 != 0) {
      throw new IllegalArgumentException(
          "Il faut des paires (stock, employés) pour l'usine " + country);
    }
    this.country = country;
    List<Warehouse> list = new ArrayList<>();
    for (int i = 0; i < values.length; i += 2) {
      list.add(new Warehouse(Integer.parseInt(values[i]),
          Integer.parseInt(values[i + 1])));
    }
    this.warehouses = List.copyOf(list);
  }

  // additionne le stock de tout les entrepots
  public int productionCapacity() {
    return warehouses.stream().mapToInt(Warehouse::getStock).sum();
  }

  // produit le rapport de l'usine.
  public String report() {
    String prefix = country.substring(0, 1).toUpperCase();
    List<String> parts = new ArrayList<>();
    for (int i = 0; i < warehouses.size(); i++) {
      parts.add(warehouses.get(i).report(prefix, i + 1));
    }
    return prefix + ":<" + String.join(",", parts) + ">";
  }
}
