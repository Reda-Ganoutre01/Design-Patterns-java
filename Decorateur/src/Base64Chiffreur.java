import java.util.Base64;

public class Base64Chiffreur implements Chiffreur {
    @Override
    public String chiffrer(String message) {

        return Base64.getEncoder().encodeToString(message.getBytes());
    }
}