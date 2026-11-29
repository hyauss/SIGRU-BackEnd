package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.TipoUsuario;

@Service
public class TokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-hours:2}")
    private long expirationHours;

    // =========================
    // GERAR TOKEN
    // =========================
    public String gerarToken(String subject, String id, TipoUsuario tipoUsuario) {
        return gerarToken(subject, id, tipoUsuario, null);
    }

    public String gerarToken(
        String subject,
        String id,
        TipoUsuario tipoUsuario,
        String ambulancePlate) {

        Algorithm algorithm = Algorithm.HMAC256(secret);

        JWTCreator.Builder builder = JWT.create()
            .withIssuer("br.mackenzie.it.smarcities.ambulancemonitor")
            .withSubject(subject)
            .withClaim("id", id)
            .withClaim("tipo", tipoUsuario.name())
            .withExpiresAt(
                    Instant.now().plus(expirationHours, ChronoUnit.HOURS));

        if (ambulancePlate != null) {
            builder.withClaim("ambulancePlate", ambulancePlate);
        }

        return builder.sign(algorithm);
    }

    // =========================
    // VALIDAR TOKEN
    // =========================
    public String validarToken(String token) {

        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("br.mackenzie.it.smarcities.ambulancemonitor")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException e) {
            return null;
        }
    }

    // =========================
    // VALIDAR E OBTER TOKEN
    // =========================
    public DecodedJWT validarEObterToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("br.mackenzie.it.smarcities.ambulancemonitor")
                    .build()
                    .verify(token);
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
