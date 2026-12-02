package org.example;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

final class Senha {
    private static final SecureRandom RANDOM = new SecureRandom();

    private Senha() {
    }

    static String criar(char[] senha) {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(sal) + ":" + encoder.encodeToString(derivar(senha, sal));
    }

    static boolean confere(char[] senha, String senhaHash) {
        String[] partes = senhaHash.split(":", 2);
        Base64.Decoder decoder = Base64.getDecoder();
        byte[] sal = decoder.decode(partes[0]);
        byte[] hash = decoder.decode(partes[1]);
        return MessageDigest.isEqual(hash, derivar(senha, sal));
    }

    private static byte[] derivar(char[] senha, byte[] sal) {
        PBEKeySpec especificacao = new PBEKeySpec(senha, sal, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível nesta instalação Java.", e);
        } finally {
            especificacao.clearPassword();
        }
    }
}
