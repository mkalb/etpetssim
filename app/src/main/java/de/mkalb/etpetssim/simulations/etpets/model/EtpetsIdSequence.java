package de.mkalb.etpetssim.simulations.etpets.model;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sequence of the ascending IDs of the initial ET Pets pets and of the eggs, starting at the initial value.
 *
 * <p>A pet that hatches keeps the ID of its egg.
 */
public final class EtpetsIdSequence {

    private final AtomicInteger nextValue;

    public EtpetsIdSequence(int initialValue) {
        nextValue = new AtomicInteger(initialValue);
    }

    public int next() {
        return nextValue.getAndIncrement();
    }

}
