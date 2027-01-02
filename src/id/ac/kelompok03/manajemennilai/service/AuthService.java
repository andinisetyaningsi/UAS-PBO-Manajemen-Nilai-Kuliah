package id.ac.kelompok03.manajemennilai.service;

import id.ac.kelompok03.manajemennilai.dao.UserDAO;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {

    private static final Logger LOGGER =
        Logger.getLogger(AuthService.class.getName());

    private static final Set<String> ROLE_VALID =
        Set.of("ADMIN", "DOSEN", "MAHASISWA");

    private static final SecureRandom SECURE_RANDOM =
        new SecureRandom();

    private static final int PBKDF2_ITERATIONS = 210_000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;

    private final UserDAO userDAO = new UserDAO();

    // Data sesi pengguna setelah login berhasil
    public record UserSession(
        long idUser,
        String username,
        String role
    ) {}

    // Proses autentikasi pengguna
    public Optional<UserSession> authenticate(
        String username,
        char[] password
    ) {

        if (username == null || username.isBlank()
                || password == null || password.length == 0) {
            return Optional.empty();
        }

        try {

            Optional<UserDAO.UserAccount> hasil =
                userDAO.cariUser(username.trim());

            if (hasil.isEmpty()) {
                return Optional.empty();
            }

            UserDAO.UserAccount akun = hasil.get();

            // Memeriksa status akun
            if (!"AKTIF".equalsIgnoreCase(
                    akun.statusAkun() == null
                        ? ""
                        : akun.statusAkun().trim()
                )) {
                return Optional.empty();
            }

            // Memeriksa role pengguna
            String role = akun.role() == null
                ? ""
                : akun.role().trim().toUpperCase(Locale.ROOT);

            if (!ROLE_VALID.contains(role)) {
                return Optional.empty();
            }

            String passwordHash = akun.passwordHash();

            boolean passwordValid = false;

            // Memeriksa password PBKDF2
            if (isPbkdf2Hash(passwordHash)) {

                passwordValid = verifyPassword(
                    password,
                    passwordHash
                );

            // Memeriksa password SHA-256 lama
            } else if (verifyLegacySha256(
                    password,
                    passwordHash
                )) {

                // Membuat hash PBKDF2 baru
                String passwordHashBaru =
                    hashPassword(password);

                // Memperbarui hash lama di database
                boolean berhasilDiperbarui =
                    userDAO.perbaruiPasswordHash(
                        akun.idUser(),
                        passwordHash,
                        passwordHashBaru
                    );

                if (!berhasilDiperbarui) {

                    LOGGER.warning(
                        "Password berhasil diverifikasi, "
                        + "tetapi pembaruan hash gagal."
                    );

                    return Optional.empty();
                }

                passwordValid = true;
            }

            if (!passwordValid) {
                return Optional.empty();
            }

            return Optional.of(
                new UserSession(
                    akun.idUser(),
                    akun.username(),
                    role
                )
            );

        } catch (
            java.sql.SQLException |
            GeneralSecurityException e
        ) {

            LOGGER.log(
                Level.SEVERE,
                "Gagal melakukan autentikasi pengguna.",
                e
            );

            return Optional.empty();
        }
    }

    // Memeriksa apakah hash menggunakan format PBKDF2
    private boolean isPbkdf2Hash(String storedHash) {

        return storedHash != null
            && storedHash.startsWith("pbkdf2_sha256$");
    }

    // Memverifikasi password PBKDF2-HMAC-SHA256
    private boolean verifyPassword(
        char[] password,
        String storedHash
    ) {

        if (password == null || storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split("\\$", -1);

        if (parts.length != 4
                || !"pbkdf2_sha256".equals(parts[0])) {
            return false;
        }

        byte[] salt = null;
        byte[] expectedHash = null;
        byte[] actualHash = null;

        char[] passwordCopy = Arrays.copyOf(
            password,
            password.length
        );

        PBEKeySpec spec = null;

        try {

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 10000 || iterations > 2000000) {
                return false;
            }

            salt = HexFormat.of().parseHex(parts[2]);

            expectedHash = HexFormat.of().parseHex(parts[3]);

            if (salt.length < 16
                    || expectedHash.length != HASH_LENGTH) {
                return false;
            }

            spec = new PBEKeySpec(
                passwordCopy,
                salt,
                iterations,
                expectedHash.length * 8
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            actualHash = factory.generateSecret(
                spec
            ).getEncoded();

            return MessageDigest.isEqual(
                actualHash,
                expectedHash
            );

        } catch (
            GeneralSecurityException |
            IllegalArgumentException e
        ) {

            LOGGER.log(
                Level.WARNING,
                "Verifikasi password PBKDF2 gagal.",
                e
            );

            return false;

        } finally {

            if (spec != null) {
                spec.clearPassword();
            }

            Arrays.fill(passwordCopy, '\0');

            if (salt != null) {
                Arrays.fill(salt, (byte) 0);
            }

            if (expectedHash != null) {
                Arrays.fill(expectedHash, (byte) 0);
            }

            if (actualHash != null) {
                Arrays.fill(actualHash, (byte) 0);
            }
        }
    }

    // Memverifikasi password SHA-256 dari kode lama
    private boolean verifyLegacySha256(
        char[] password,
        String storedHash
    ) {

        if (password == null || storedHash == null) {
            return false;
        }

        String hash = storedHash.trim();

        // Hash SHA-256 harus berupa 64 karakter hexadecimal
        if (!hash.matches("(?i)[0-9a-f]{64}")) {
            return false;
        }

        byte[] passwordBytes = null;
        byte[] expectedHash = null;
        byte[] actualHash = null;

        ByteBuffer encodedPassword = null;

        try {

            expectedHash = HexFormat.of().parseHex(hash);

            // Mengubah password menjadi byte UTF-8
            encodedPassword = StandardCharsets.UTF_8.encode(
                CharBuffer.wrap(password)
            );

            passwordBytes = new byte[
                encodedPassword.remaining()
            ];

            encodedPassword.get(passwordBytes);

            // Menghasilkan hash SHA-256
            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            actualHash = digest.digest(passwordBytes);

            // Membandingkan kedua hash
            return MessageDigest.isEqual(
                actualHash,
                expectedHash
            );

        } catch (
            GeneralSecurityException |
            IllegalArgumentException e
        ) {

            LOGGER.log(
                Level.WARNING,
                "Verifikasi password SHA-256 gagal.",
                e
            );

            return false;

        } finally {

            if (passwordBytes != null) {
                Arrays.fill(passwordBytes, (byte) 0);
            }

            if (expectedHash != null) {
                Arrays.fill(expectedHash, (byte) 0);
            }

            if (actualHash != null) {
                Arrays.fill(actualHash, (byte) 0);
            }

            if (encodedPassword != null
                    && encodedPassword.hasArray()) {
                Arrays.fill(
                    encodedPassword.array(),
                    (byte) 0
                );
            }
        }
    }

    // Membuat hash password PBKDF2 baru
    private String hashPassword(
        char[] password
    ) throws GeneralSecurityException {

        byte[] salt = new byte[SALT_LENGTH];
        byte[] hash = null;

        char[] passwordCopy = Arrays.copyOf(
            password,
            password.length
        );

        PBEKeySpec spec = null;

        try {

            SECURE_RANDOM.nextBytes(salt);

            spec = new PBEKeySpec(
                passwordCopy,
                salt,
                PBKDF2_ITERATIONS,
                HASH_LENGTH * 8
            );

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            hash = factory.generateSecret(
                spec
            ).getEncoded();

            return "pbkdf2_sha256$"
                + PBKDF2_ITERATIONS
                + "$"
                + HexFormat.of().formatHex(salt)
                + "$"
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

    // Kompatibilitas sementara dengan LoginFrame lama
    public boolean login(
        String username,
        String password
    ) {

        if (password == null) {
            return false;
        }

        char[] passwordChars = password.toCharArray();

        try {

            return authenticate(
                username,
                passwordChars
            ).isPresent();

        } finally {

            Arrays.fill(passwordChars, '\0');
        }
    }

    // Mengambil role pengguna
    // Dipertahankan sementara untuk LoginFrame lama
    public String getRole(String username) {

        try {

            Optional<UserDAO.UserAccount> hasil =
                userDAO.cariUser(username);

            if (hasil.isPresent()) {
                return hasil.get().role();
            }

        } catch (java.sql.SQLException e) {

            LOGGER.log(
                Level.SEVERE,
                "Gagal mengambil role pengguna.",
                e
            );
        }

        return null;
    }
}