import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Company {
    private final String ceo;
    private final List<Factory> factories;

    private Company(CompanyBuilder b) {
        this.ceo = b.ceo;
        this.factories = List.copyOf(b.factories);
    }

    public static CompanyBuilder builder() {
        return new CompanyBuilder();
    }
    public int currentProductionCapacity() {
        return factories.stream().mapToInt(Factory::productionCapacity).sum();
    }

    // Exemple Affichage de report: "FatimaZahra:|M:<...>, S:<...>|"
    public String report() {
        String factoriesReport = factories.stream()
                .map(Factory::report)
                .collect(Collectors.joining(", "));
        return ceo.replace(" ", "") + ":|" + factoriesReport + "|";
    }

    public static class CompanyBuilder {
        private String ceo;
        private final List<Factory> factories = new ArrayList<>();

        public CompanyBuilder ceo(String ceo) {
            this.ceo = ceo;
            return this;
        }

        public CompanyBuilder factory(String country, String... values) {
            this.factories.add(new Factory(country, values));
            return this;
        }
        // builder pattern
        public Company build() {
            if (ceo == null || ceo.isBlank()) {
                throw new IllegalStateException("Le CEO est obligatoire.");
            }
            if (factories.isEmpty()) {
                throw new IllegalStateException("Au moins une usine est requise.");
            }
            return new Company(this);
        }
    }
}
