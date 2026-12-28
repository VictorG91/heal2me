package com.heal2me.heal2me.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.heal2me.heal2me.exceptions.TooManyAttemptsException;

class LoginAttemptLimiterTest {

    private final MutableClock clock = new MutableClock();
    private final LoginAttemptLimiter limiter = new LoginAttemptLimiter(clock);

    @Test
    void blocksTheSixthAttemptUntilTheWindowEnds() {
        registerTimes(5);
        assertThatThrownBy(() -> limiter.register("a")).isInstanceOf(TooManyAttemptsException.class);
        assertThatCode(() -> limiter.register("b")).doesNotThrowAnyException();

        // Insistir no alarga el bloqueo
        clock.now = clock.now.plus(Duration.ofMinutes(14));
        assertThatThrownBy(() -> limiter.register("a")).hasMessageContaining("2 minutos");
        clock.now = clock.now.plus(Duration.ofMinutes(1));
        assertThatCode(() -> limiter.register("a")).doesNotThrowAnyException();
    }

    @Test
    void aCorrectLoginStartsFromZero() {
        registerTimes(5);
        limiter.reset("a");
        assertThatCode(() -> registerTimes(5)).doesNotThrowAnyException();
    }

    @Test
    void simultaneousAttemptsCannotExceedTheLimit() {
        long allowed = IntStream.range(0, 200).parallel().filter(i -> {
            try {
                limiter.register("a");
                return true;
            } catch (TooManyAttemptsException e) {
                return false;
            }
        }).count();
        assertThat(allowed).isEqualTo(5);
    }

    private void registerTimes(int times) {
        for (int i = 0; i < times; i++) {
            limiter.register("a");
        }
    }

    private static class MutableClock extends Clock {

        private Instant now = Instant.parse("2026-01-01T10:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
