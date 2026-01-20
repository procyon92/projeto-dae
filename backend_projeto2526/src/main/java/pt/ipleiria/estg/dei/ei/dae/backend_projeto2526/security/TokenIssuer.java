package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security;

import io.jsonwebtoken.Jwts;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class TokenIssuer {
    
    // Encapsulamento: A chave agora é privada
    private static final byte[] SECRET_KEY = "veRysup3rstr0nginv1ncible5ecretkeY@academics.dae.ipleiria".getBytes();
    
    public static final long EXPIRY_MINS = 60L;

    // Método utilitário público para fornecer a chave formatada a quem precisa (ex: Filtros)
    public static SecretKey getSecretKey() {
        return new SecretKeySpec(SECRET_KEY, "HmacSHA256");
    }

    public static String issue(String username, String role) {
        var expiryPeriod = LocalDateTime.now().plusMinutes(EXPIRY_MINS);
        var expirationDateTime = Date.from(
                expiryPeriod.atZone(ZoneId.systemDefault()).toInstant()
        );

        // Usamos o getter interno para obter a chave
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuer("dae_project")
                .issuedAt(new Date())
                .expiration(expirationDateTime)
                .signWith(getSecretKey(), Jwts.SIG.HS256) 
                .compact();
    }

    public static String validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSecretKey()) // 👈 Sintaxe nova (0.12.x)
                    .build()
                    .parseSignedClaims(token)   // 👈 Sintaxe nova para JWS
                    .getPayload()               // 👈 Antes era .getBody()
                    .getSubject();
        } catch (Exception e) {
            e.printStackTrace(); // Descomenta se quiseres ver o erro no log
            return null; // Token inválido ou expirado
        }
    }
}