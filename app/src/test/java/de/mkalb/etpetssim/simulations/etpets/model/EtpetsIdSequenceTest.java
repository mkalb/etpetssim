package de.mkalb.etpetssim.simulations.etpets.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class EtpetsIdSequenceTest {

    @Test
    void testNext() {
        var idSequence = new EtpetsIdSequence(Integer.MAX_VALUE);

        long firstId = idSequence.next();
        long secondId = idSequence.next();

        assertAll(
                () -> assertEquals(Integer.MAX_VALUE, firstId),
                () -> assertEquals(Integer.MAX_VALUE + 1L, secondId)
        );
    }

}
