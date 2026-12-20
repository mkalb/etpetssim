package de.mkalb.etpetssim.simulations.core.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class AgentOverviewRowTest {

    @Test
    void testRecord() {
        GridCoordinate coordinate = new GridCoordinate(2, 3);
        List<Integer> values = Arrays.asList(5, null);

        AgentOverviewRow row = new AgentOverviewRow(7L, coordinate, "test.status", values);
        values.set(0, 6);

        assertAll(
                () -> assertEquals(7L, row.id()),
                () -> assertEquals(coordinate, row.coordinate()),
                () -> assertEquals("test.status", row.statusKey()),
                () -> assertEquals(Arrays.asList(5, null), row.values()),
                () -> assertThrows(UnsupportedOperationException.class, () -> row.values().set(0, 1))
        );
    }

}
