public class App {
    public static void main(String[] args) {
        // Test 1 : structure de l'entreprise

        System.out.println("=== Test 1: Affichage de la structure d'une entreprise ===");
        Company company1 = Company.builder()
                .ceo("Fatima Zahra")
                .factory("Maroc", "500", "50", "300", "40", "200", "30")
                .factory("Senegal", "400", "35", "250", "25")
                .build();

        // comparaison entre un rapport attendu et le rapport réellement produit
        String expectedReport1 =
            "FatimaZahra:|M:<Me1:500-50,Me2:300-40,Me3:200-30>, S:<Se1:400-35,Se2:250-25>|";
        String actualReport1 = company1.report();

        System.out.println("Résultat attendu : " + expectedReport1);
        System.out.println("Résultat obtenu  : " + actualReport1);
        System.out.println("Test réussi ? " + expectedReport1.equals(actualReport1));

        // Test 2 : capacité de production totale
        System.out.println("\n=== Test 2: Calcul de la capacité de production totale ===");
        Company company2 = Company.builder()
                .ceo("Ahmed")
                .factory("Maroc", "500", "50", "300", "40", "200", "30")
                .factory("Senegal", "400", "35", "250", "25")
                .build();

        //comparaison entre la capacité attendue et la capacité calculée.
        int expectedCapacity = 500 + 300 + 200 + 400 + 250; // = 1650
        int actualCapacity = company2.currentProductionCapacity();

        System.out.println("Capacité attendue : " + expectedCapacity);
        System.out.println("Capacité obtenue  : " + actualCapacity);
        System.out.println("Test réussi ? " + (expectedCapacity == actualCapacity));
    }
}
