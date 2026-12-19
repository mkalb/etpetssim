package de.mkalb.etpetssim.simulations.etpets.model;

import java.util.concurrent.atomic.AtomicLong;

/**
 * ID sequence of Extraterrestrial pets that assigns ascending IDs to the initial pets and the eggs, starting at the
 * initial value.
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
