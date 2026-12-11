package de.mkalb.etpetssim.simulations.core.viewmodel;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ConfigDependentChoicesTest {

    private static ConfigDependentChoices<String> createChoices(String... choices) {
        ConfigDependentChoices<String> configDependentChoices = new ConfigDependentChoices<>();
        configDependentChoices.updateAvailableChoices(List.of(choices));
        return configDependentChoices;
    }

    @Test
    void testConstructor() {
        ConfigDependentChoices<String> choices = new ConfigDependentChoices<>();

        assertAll(
                () -> assertTrue(choices.availableChoices().isEmpty()),
                () -> assertFalse(choices.choicesAvailableProperty().get()),
                () -> assertNull(choices.getSelectedChoice())
        );
    }

    @Test
    void testAvailableChoicesRejectsModification() {
        ConfigDependentChoices<String> choices = createChoices("a");

        assertThrows(UnsupportedOperationException.class, () -> choices.availableChoices().add("b"));
    }

    @Test
    void testChoicesAvailableProperty() {
        ConfigDependentChoices<String> choices = new ConfigDependentChoices<>();
        var choicesAvailable = choices.choicesAvailableProperty();

        choices.updateAvailableChoices(List.of("a"));
        boolean availableWithChoice = choicesAvailable.get();
        choices.updateAvailableChoices(List.of());

        assertAll(
                () -> assertTrue(availableWithChoice),
                () -> assertFalse(choicesAvailable.get()),
                () -> assertSame(choicesAvailable, choices.choicesAvailableProperty())
        );
    }

    @Test
    void testSetSelectedChoice() {
        ConfigDependentChoices<String> choices = createChoices("a", "b");

        choices.setSelectedChoice("b");

        assertAll(
                () -> assertEquals("b", choices.getSelectedChoice()),
                () -> assertEquals("b", choices.selectedChoiceProperty().get())
        );
    }

    @Test
    void testSetSelectedChoiceAcceptsNull() {
        ConfigDependentChoices<String> choices = createChoices("a", "b");

        choices.setSelectedChoice(null);

        assertNull(choices.getSelectedChoice());
    }

    @Test
    void testSetSelectedChoiceIgnoresUnavailableChoice() {
        ConfigDependentChoices<String> choices = createChoices("a", "b");

        choices.setSelectedChoice("c");

        assertEquals("a", choices.getSelectedChoice());
    }

    @Test
    void testUpdateAvailableChoices() {
        ConfigDependentChoices<String> choices = createChoices("a", "b");

        assertAll(
                () -> assertEquals(List.of("a", "b"), choices.availableChoices()),
                () -> assertEquals("a", choices.getSelectedChoice())
        );
    }

    @Test
    void testUpdateAvailableChoicesKeepsValidSelection() {
        ConfigDependentChoices<String> choices = createChoices("a", "b", "c");
        choices.setSelectedChoice("b");

        choices.updateAvailableChoices(List.of("c", "b"));

        assertAll(
                () -> assertEquals(List.of("c", "b"), choices.availableChoices()),
                () -> assertEquals("b", choices.getSelectedChoice())
        );
    }

    @Test
    void testUpdateAvailableChoicesKeepsEqualSelection() {
        ConfigDependentChoices<TestChoice> choices = new ConfigDependentChoices<>();
        choices.updateAvailableChoices(List.of(new TestChoice("a"), new TestChoice("b")));
        choices.setSelectedChoice(new TestChoice("b"));

        choices.updateAvailableChoices(List.of(new TestChoice("c"), new TestChoice("b")));

        assertEquals(new TestChoice("b"), choices.getSelectedChoice());
    }

    @Test
    void testUpdateAvailableChoicesSelectsFirstChoiceWhenSelectionIsUnavailable() {
        ConfigDependentChoices<String> choices = createChoices("a", "b");
        choices.setSelectedChoice("b");

        choices.updateAvailableChoices(List.of("c", "d"));

        assertEquals("c", choices.getSelectedChoice());
    }

    @Test
    void testUpdateAvailableChoicesClearsSelectionForEmptyList() {
        ConfigDependentChoices<String> choices = createChoices("a", "b");

        choices.updateAvailableChoices(List.of());

        assertAll(
                () -> assertTrue(choices.availableChoices().isEmpty()),
                () -> assertNull(choices.getSelectedChoice())
        );
    }

    @Test
    void testUpdateAvailableChoicesSelectsFirstChoiceAfterEmptyList() {
        ConfigDependentChoices<String> choices = createChoices();

        choices.updateAvailableChoices(List.of("a", "b"));

        assertEquals("a", choices.getSelectedChoice());
    }

    private record TestChoice(String id) {
    }

}
