package com.pragma.plazoleta.users.infrastructure.out.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.infrastructure.configuration.JwtProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenGeneratorAdapterTest {

    private static final String ISSUER = "ms-plazoleta-users";
    private static final Duration EXPIRATION = Duration.ofHours(1);

    private static KeyPair keyPair;
    private static KeyPair otherKeyPair;

    @BeforeAll
    static void generateKeys() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();
        otherKeyPair = generator.generateKeyPair();
    }

    @Test
    void generateToken_includesSubjectRoleIssuerAndExpiration() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtTokenGeneratorAdapter adapter = adapterWithClock(Clock.fixed(now, ZoneOffset.UTC));

        String token = adapter.generateToken(owner());
        Jwt jwt = decoderFor(keyPair).decode(token);

        assertEquals("7", jwt.getSubject());
        assertEquals("OWNER", jwt.getClaimAsString(JwtTokenGeneratorAdapter.ROLE_CLAIM));
        assertEquals("ana@correo.com", jwt.getClaimAsString(JwtTokenGeneratorAdapter.EMAIL_CLAIM));
        assertEquals(ISSUER, jwt.getClaimAsString("iss"));
        assertEquals(now, jwt.getIssuedAt());
        assertEquals(now.plus(EXPIRATION), jwt.getExpiresAt());
        assertEquals("RS256", jwt.getHeaders().get("alg"));
    }

    @Test
    void generateToken_cannotBeVerifiedWithAnotherPublicKey() {
        JwtTokenGeneratorAdapter adapter = adapterWithClock(Clock.systemUTC());

        String token = adapter.generateToken(owner());
        JwtDecoder foreignDecoder = decoderFor(otherKeyPair);

        assertThrows(JwtException.class, () -> foreignDecoder.decode(token));
    }

    @Test
    void generateToken_whenExpired_isRejectedByDecoder() {
        Clock twoHoursAgo = Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC);
        JwtTokenGeneratorAdapter adapter = adapterWithClock(twoHoursAgo);

        String token = adapter.generateToken(owner());
        JwtDecoder decoder = decoderFor(keyPair);

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    private JwtTokenGeneratorAdapter adapterWithClock(Clock clock) {
        RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .build();
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
        return new JwtTokenGeneratorAdapter(encoder, new JwtProperties(ISSUER, EXPIRATION), clock);
    }

    private JwtDecoder decoderFor(KeyPair pair) {
        return NimbusJwtDecoder.withPublicKey((RSAPublicKey) pair.getPublic()).build();
    }

    private User owner() {
        return new User(7L, "Ana", "Pérez", "1020304050", "+573005698325",
                null, "ana@correo.com", "hash", Role.OWNER, null);
    }
}