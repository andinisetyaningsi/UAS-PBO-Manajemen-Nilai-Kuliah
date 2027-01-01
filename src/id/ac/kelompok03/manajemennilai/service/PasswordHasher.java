
package id.ac.kelompok03.manajemennilai.service;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final int ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private static final SecureRandom RANDOM =
        new SecureRandom();

    private PasswordHasher() {
    }

    // Menghasilkan hash password dengan PBKDF2
    public static String hashPassword(
        char[] password
    ) throws GeneralSecurityException {

        if (password == null || password.length == 0) {
            throw new IllegalArgumentException(
                "Password tidak boleh kosong."
            );
        }

        char[] passwordCopy = Arrays.copyOf(
            password,
            password.length
        );

        byte[] salt = new byte[SALT_LENGTH];
        byte[] hash = null;

        PBEKeySpec spec = null;

        try {

            RANDOM.nextBytes(salt);

            spec = new PBEKeySpec(
                passwordCopy,
                salt,
                ITERATIONS,
                KEY_LENGTH
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            hash = factory.generateSecret(
                spec
            ).getEncoded();

            return "pbkdf2_sha256$"
                + ITERATIONS + "$"
                + HexFormat.of().formatHex(salt) + "$"
                + HexFormat.of().formatHex(hash);

        } finally {

            if (spec != null) {
                spec.clearPassword();
            }

            Arrays.fill(passwordCopy, '\0');
            Arrays.fill(salt, (byte) 0);

            if (hash != null) {
                Arrays.fill(hash, (byte) 0);
            }
        }
    }
}
