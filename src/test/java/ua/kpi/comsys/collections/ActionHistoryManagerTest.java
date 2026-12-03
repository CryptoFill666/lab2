package ua.kpi.comsys.collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ActionHistoryManagerTest {

    private ActionHistoryManager manager;

    @BeforeEach
    void setUp() {
        manager = new ActionHistoryManager(3);
    }

    // ---------- constructor ----------

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void constructorRejectsNonPositiveCapacity(int capacity) {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> new ActionHistoryManager(capacity));
        assertEquals("maxCapacity must be greater than 0", ex.getMessage());
    }

    @Test
    void constructorAcceptsMinimalCapacity() {
        assertDoesNotThrow(() -> new ActionHistoryManager(1));
    }

    @Test
    void newManagerIsEmpty() {
        assertEquals(0, manager.getHistorySize());
        assertTrue(manager.getHistory().isEmpty());
        assertNull(manager.peekRecentAction());
        assertNull(manager.undo());
    }

    // ---------- performAction ----------

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   ", "\t", "\n"})
    void performActionRejectsNullAndBlank(String action) {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> manager.performAction(action));
        assertEquals("Action cannot be null or blank", ex.getMessage());
        assertEquals(0, manager.getHistorySize());
    }

    @Test
    void performActionAddsMostRecentFirst() {
        manager.performAction("a");
        manager.performAction("b");
        assertEquals(List.of("b", "a"), manager.getHistory());
        assertEquals("b", manager.peekRecentAction());
        assertEquals(2, manager.getHistorySize());
    }

    @Test
    void performActionKeepsExactlyMaxCapacityWithoutEviction() {
        manager.performAction("a");
        manager.performAction("b");
        manager.performAction("c");
        assertEquals(List.of("c", "b", "a"), manager.getHistory());
        assertEquals(3, manager.getHistorySize());
    }

    @Test
    void performActionEvictsOldestWhenCapacityExceeded() {
        manager.performAction("a");
        manager.performAction("b");
        manager.performAction("c");
        manager.performAction("d");
        assertEquals(List.of("d", "c", "b"), manager.getHistory());
        assertEquals(3, manager.getHistorySize());
    }

    @Test
    void capacityOneKeepsOnlyLastAction() {
        ActionHistoryManager single = new ActionHistoryManager(1);
        single.performAction("a");
        single.performAction("b");
        assertEquals(List.of("b"), single.getHistory());
        assertEquals("b", single.undo());
        assertNull(single.undo());
    }

    @Test
    void duplicateActionsAreStored() {
        manager.performAction("a");
        manager.performAction("a");
        assertEquals(List.of("a", "a"), manager.getHistory());
    }

    // ---------- undo ----------

    @Test
    void undoReturnsAndRemovesNewestActionLifo() {
        manager.performAction("a");
        manager.performAction("b");
        manager.performAction("c");
        assertEquals("c", manager.undo());
        assertEquals("b", manager.undo());
        assertEquals(1, manager.getHistorySize());
        assertEquals("a", manager.undo());
        assertNull(manager.undo());
        assertEquals(0, manager.getHistorySize());
    }

    // ---------- peekRecentAction ----------

    @Test
    void peekDoesNotRemoveAction() {
        manager.performAction("a");
        assertEquals("a", manager.peekRecentAction());
        assertEquals("a", manager.peekRecentAction());
        assertEquals(1, manager.getHistorySize());
    }

    // ---------- getHistory ----------

    @Test
    void getHistoryReturnsCopyThatDoesNotAffectInternalState() {
        manager.performAction("a");
        manager.performAction("b");
        List<String> copy = manager.getHistory();
        copy.clear();
        copy.add("x");
        assertEquals(List.of("b", "a"), manager.getHistory());
        assertEquals(2, manager.getHistorySize());
    }

    @Test
    void getHistoryOnEmptyReturnsEmptyModifiableList() {
        List<String> history = manager.getHistory();
        assertTrue(history.isEmpty());
        assertDoesNotThrow(() -> history.add("x"));
    }

    // ---------- clear ----------

    @Test
    void clearRemovesAllActions() {
        manager.performAction("a");
        manager.performAction("b");
        manager.clear();
        assertEquals(0, manager.getHistorySize());
        assertTrue(manager.getHistory().isEmpty());
        assertNull(manager.peekRecentAction());
    }

    @Test
    void managerIsUsableAfterClear() {
        manager.performAction("a");
        manager.clear();
        manager.performAction("b");
        assertEquals(List.of("b"), manager.getHistory());
    }
}
