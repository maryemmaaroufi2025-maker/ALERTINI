package tn.alertini.service;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotDePasse {
    private MotDePasse() { }

    public static String hacher(String mdp) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel) + ":" + calculer(mdp, sel);
    }
    public static boolean verifier(String mdp, String stocke) {
        String[] p = stocke.split(":");
        byte[] sel = Base64.getDecoder().decode(p[0]);
        return MessageDigest.isEqual(calculer(mdp, sel).getBytes(), p[1].getBytes());
    }
    private static String calculer(String mdp, byte[] sel) {
        try {
            var spec = new PBEKeySpec(mdp.toCharArray(), sel, 100_000, 256);
            var f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(f.generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}