package ec.uce.productos;

import java.net.InetAddress;
import java.net.UnknownHostException;
//identificar cual instancia se esta ejecutando
public record Instancia(String hostname, String ip) {

    private static final Instancia ACTUAL = leer();

    public static Instancia actual() {
        return ACTUAL;
    }

    private static Instancia leer() {
        try {
            InetAddress local = InetAddress.getLocalHost();
            return new Instancia(local.getHostName(), local.getHostAddress());
        } catch (UnknownHostException e) {
            return new Instancia("desconocido", "desconocida");
        }
    }
}
