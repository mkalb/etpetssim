package de.mkalb.etpetssim.simulations.sugar.model;

import de.mkalb.etpetssim.engine.GridCoordinate;
import de.mkalb.etpetssim.simulations.sugar.model.entity.Sugar;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;

import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createAgent;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createConfig;
import static de.mkalb.etpetssim.simulations.sugar.model.SugarLogicTestSupport.createGridModel;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class SugarCensusTest {

    @Test
    void testFrom() {
        SugarConfig config = createConfig(1, 1);
        SugarGridModel model = createGridModel(config);
        model.resourceModel().setEntity(new GridCoordinate(1, 1), new Sugar(4, 3));
        model.resourceModel().setEntity(new GridCoordinate(2, 1), new Sugar(4, 0));
        model.resourceModel().setEntity(new GridCoordinate(3, 1), new Sugar(2, 2));
        model.agentModel().setEntity(new GridCoordinate(1, 1), createAgent(config, 0, 0));
        model.agentModel().setEntity(new GridCoordinate(5, 5), createAgent(config, 10, 0));

        assertEquals(new SugarCensus(3, 2, 5, 50), SugarCensus.from(model));
    }

    @Test
    void testFromReturnsZerosForEmptyModel() {
        assertEquals(new SugarCensus(0, 0, 0, 0), SugarCensus.from(createGridModel(createConfig(1, 1))));
    }

    @ParameterizedTest
    @CsvSource({
            "'',          0",
            "7,           0",
            "0 0,         0",
            "5 5 5 5,     0",
            "0 10,       50",
            "0 0 0 10,   75",
            "10 0 0 0,   75",
            "1 2 3 4,    25",
            "1 1 1 2,    15"
    })
    void testComputeGiniPercent(String values, int expected) {
        List<Integer> valueList = values.isBlank()
                ? List.of()
                : Arrays.stream(values.split(" ")).map(Integer::valueOf).toList();

        assertEquals(expected, SugarCensus.computeGiniPercent(valueList));
    }

}
