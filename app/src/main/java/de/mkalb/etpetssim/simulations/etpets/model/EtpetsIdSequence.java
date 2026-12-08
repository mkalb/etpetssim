package de.mkalb.etpetssim.simulations.etpets.model;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Sequence of the ascending IDs of the initial ET Pets pets and of the eggs, starting at the initial value.
 *
 * <p>A pet that hatches keeps the ID of its egg.
 */
public final class EtpetsIdSequence {

    private final AtomicLong nextValue;

    public EtpetsIdSequence(long initialValue) {
        nextValue = new AtomicLong(initialValue);
    }

    public long next() {
        return nextValue.getAndIncrement();
    }

}
