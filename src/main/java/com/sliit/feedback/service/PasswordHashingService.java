package com.sliit.feedback.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Hashes staff passwords with PBKDF2, a fresh random salt, and a configurable work factor. */
@Service
public class PasswordHashingService {
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int KEY_LENGTH_BITS = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private final SecureRandom secureRandom = new SecureRandom();
    private final int iterations;

    /** Reads the hashing work factor from application properties.
     * @param iterations number of PBKDF2 rounds to apply
     * @throws IllegalArgumentException when the work factor is too low
     */
    public PasswordHashingService(@Value("${feedback.auth.pbkdf2-iterations:210000}") int iterations) {
        if (iterations < 10000) throw new IllegalArgumentException("PBKDF2 iterations must be at least 10000");
        this.iterations = iterations;
    }

    /** Creates a salted password hash suitable for storing in the users table.
     * @param password plain password to hash
     * @return encoded algorithm, work factor, salt, and derived hash
     * @throws IllegalArgumentException when the password is shorter than 12 characters
     */
    public String hash(String password) {
        if (password == null || password.length() < 12) {
            throw new IllegalArgumentException("Password must contain at least 12 characters");
        }
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = derive(password, salt, iterations);
        return "pbkdf2-sha256$" + iterations + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(derived);
    }

    /** Checks a password against its encoded hash without storing the plain password.
     * @param password plain password to check
     * @param encodedHash stored algorithm, work factor, salt, and derived hash
     * @return true when the password matches the encoded hash
     */
    public boolean matches(String password, String encodedHash) {
        if (password == null || encodedHash == null) return false;
        String[] pieces = encodedHash.split("\\$", -1);
        if (pieces.length != 4 || !"pbkdf2-sha256".equals(pieces[0])) return false;
        try {
            int storedIterations = Integer.parseInt(pieces[1]);
            if (storedIterations < 10000) return false;
            byte[] salt = Base64.getDecoder().decode(pieces[2]);
            byte[] expected = Base64.getDecoder().decode(pieces[3]);
            byte[] actual = derive(password, salt, storedIterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private byte[] derive(String password, byte[] salt, int workFactor) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, workFactor, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password hashing is unavailable", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
