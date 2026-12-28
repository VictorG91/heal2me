package com.heal2me.heal2me.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.heal2me.heal2me.exceptions.TooManyAttemptsException;

/**
 * Permite 5 intentos de login fallidos cada 15 minutos por cuenta y dirección IP. Se cuenta también la IP para que
 * nadie pueda dejar fuera a otra persona fallando a propósito con su DNI.
 * Los intentos se guardan en memoria: se pierden al reiniciar y no se comparten entre varios servidores.
 */
@Component
public class LoginAttemptLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEANUP_SIZE = 10_000;

    private final Map<String, Attempts> attemptsByKey = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptLimiter() {
        this(Clock.systemUTC());
    }

    LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    /**
     * Cuenta el intento antes de comprobar la contraseña, para que no se puedan colar muchos a la vez.
     * Si la contraseña es correcta hay que llamar a {@link #reset}.
     */
    public void register(String key) {
        Instant now = clock.instant();
        if (attemptsByKey.size() > CLEANUP_SIZE) {
            attemptsByKey.values().removeIf(attempts -> attempts.hasExpired(now));
        }
        Attempts current = attemptsByKey.compute(key, (k, previous) -> previous == null || previous.hasExpired(now)
                ? new Attempts(1, now.plus(WINDOW))
                : new Attempts(previous.count() + 1, previous.expiresAt()));
        if (current.count() > MAX_ATTEMPTS) {
            long minutes = Duration.between(now, current.expiresAt()).toMinutes() + 1;
            throw new TooManyAttemptsException(
                    "Demasiados intentos. Vuelve a probar dentro de " + minutes + (minutes == 1 ? " minuto" : " minutos"));
        }
    }

    public void reset(String key) {
        attemptsByKey.remove(key);
    }

    private record Attempts(int count, Instant expiresAt) {

        boolean hasExpired(Instant now) {
            return !now.isBefore(expiresAt);
        }
    }
}
