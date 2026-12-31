package lab;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.UUID;

public class LoginService {
    public record Reply(String code, long seconds, String token) {}
    private final byte[] salt = new byte[16];
    private final byte[] stored;
    private int failures;
    private long until;
    boolean online = true;
    public LoginService(String secret) {
        new SecureRandom().nextBytes(salt);
        stored = hash(secret);
    }
    private byte[] hash(String s) {
        try {
            var spec = new PBEKeySpec(s.toCharArray(), salt, 600000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    byte[] digest() {return stored.clone();}
    private Reply fail(String reason) {return new Reply(reason,0,null);}
    public synchronized Reply login(String id,String password,boolean remember,boolean captchaOk,long now) {
        if (id.isBlank() || id.length()>32) return fail("ACCOUNT");
        if (password.isBlank() || password.length()<8 || password.length()>64) return fail("PASSWORD");
        if (!captchaOk) return fail("CAPTCHA");
        if (!online) return fail("UNAVAILABLE");
        if (!id.equals("admin")) return fail("INVALID");
        if (now < until) return new Reply("LOCKED",until-now,null);
        if (until != 0) {failures=0; until=0;}
        if (!MessageDigest.isEqual(stored,hash(password))) {
            if (++failures >= 5) {
                until=now+900;
                return new Reply("LOCKED",900,null);
            }
            return fail("INVALID");
        }
        failures=0;
        return new Reply("OK",remember?604800:1800,UUID.randomUUID().toString());
    }
}
