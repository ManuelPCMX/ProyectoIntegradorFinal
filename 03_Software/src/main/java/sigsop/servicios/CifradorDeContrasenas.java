package sigsop.servicios;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Deriva y verifica hashes de contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria de
 * 16 bytes (RNF-03). El hash es autodescriptivo:
 * {@code pbkdf2-sha256$iteraciones$salBase64$hashBase64}, de modo que se puede
 * aumentar el número de iteraciones sin invalidar contraseñas existentes.
 */
public final class CifradorDeContrasenas {

    /** Iteraciones recomendadas por OWASP (2023) para PBKDF2-HMAC-SHA256. */
    public static final int ITERACIONES_RECOMENDADAS = 600_000;

    private static final String PREFIJO = "pbkdf2-sha256";
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;

    private final int iteraciones;
    private final SecureRandom aleatorio = new SecureRandom();

    /**
     * Crea el cifrador.
     *
     * @param iteraciones iteraciones para los hashes nuevos (mínimo 1 000)
     */
    public CifradorDeContrasenas(int iteraciones) {
        if (iteraciones < 1_000) {
            throw new IllegalArgumentException("Se requieren al menos 1000 iteraciones");
        }
        this.iteraciones = iteraciones;
    }

    /**
     * Calcula el hash de una contraseña con una sal nueva.
     *
     * @param contrasena contraseña en claro
     * @return hash autodescriptivo
     */
    public String cifrar(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        aleatorio.nextBytes(sal);
        byte[] hash = derivar(contrasena.toCharArray(), sal, iteraciones);
        Base64.Encoder b64 = Base64.getEncoder().withoutPadding();
        return PREFIJO + "$" + iteraciones + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
    }

    /**
     * Comprueba una contraseña contra un hash almacenado en tiempo constante.
     *
     * @param contrasena contraseña en claro
     * @param almacenado hash autodescriptivo
     * @return {@code true} si coincide
     */
    public boolean verificar(String contrasena, String almacenado) {
        if (contrasena == null || almacenado == null) {
            return false;
        }
        String[] partes = almacenado.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
            return false;
        }
        try {
            int iter = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = derivar(contrasena.toCharArray(), sal, iter);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(char[] contrasena, byte[] sal, int iteraciones) {
        PBEKeySpec especificacion = new PBEKeySpec(contrasena, sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 no disponible en el JDK", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
