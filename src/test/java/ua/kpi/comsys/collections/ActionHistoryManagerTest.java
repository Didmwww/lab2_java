package ua.kpi.comsys.collections;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActionHistoryManagerTest {

    @Test
    void testConstructorInvalidCapacityThrowsException() {
        IllegalArgumentException zeroEx = assertThrows(
                IllegalArgumentException.class,
                () -> new ActionHistoryManager(0)
        );
        assertEquals("maxCapacity must be greater than 0", zeroEx.getMessage());

        IllegalArgumentException negativeEx = assertThrows(
                IllegalArgumentException.class,
                () -> new ActionHistoryManager(-5)
        );
        assertEquals("maxCapacity must be greater than 0", negativeEx.getMessage());
    }

    @Test
    void testPerformActionInvalidInputThrowsException() {
        ActionHistoryManager manager = new ActionHistoryManager(3);

        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> manager.performAction(null)
        );
        assertEquals("Action cannot be null or blank", nullEx.getMessage());

        IllegalArgumentException emptyEx = assertThrows(
                IllegalArgumentException.class,
                () -> manager.performAction("")
        );
        assertEquals("Action cannot be null or blank", emptyEx.getMessage());

        IllegalArgumentException blankEx = assertThrows(
                IllegalArgumentException.class,
                () -> manager.performAction("   \t\n ")
        );
        assertEquals("Action cannot be null or blank", blankEx.getMessage());
    }

    @Test
    void testPerformAndPeekRecentAction() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        assertNull(manager.peekRecentAction());

        manager.performAction("OPEN_FILE");
        assertEquals("OPEN_FILE", manager.peekRecentAction());
        assertEquals(1, manager.getHistorySize());

        manager.performAction("EDIT_TEXT");
        assertEquals("EDIT_TEXT", manager.peekRecentAction());
        assertEquals(2, manager.getHistorySize());
    }

    @Test
    void testUndoLifoBehaviorAndEmptyState() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        assertNull(manager.undo());

        manager.performAction("ACTION_1");
        manager.performAction("ACTION_2");
        manager.performAction("ACTION_3");

        assertEquals("ACTION_3", manager.undo());
        assertEquals(2, manager.getHistorySize());
        assertEquals("ACTION_2", manager.peekRecentAction());

        assertEquals("ACTION_2", manager.undo());
        assertEquals("ACTION_1", manager.undo());
        assertEquals(0, manager.getHistorySize());
        assertNull(manager.undo());
    }

    @Test
    void testCapacityEvictionRemovesOldestAction() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        manager.performAction("ACTION_1");
        manager.performAction("ACTION_2");
        manager.performAction("ACTION_3");
        manager.performAction("ACTION_4");

        assertEquals(3, manager.getHistorySize());
        assertEquals(List.of("ACTION_4", "ACTION_3", "ACTION_2"), manager.getHistory());
        assertEquals("ACTION_4", manager.peekRecentAction());
    }

    @Test
    void testSingleCapacityManager() {
        ActionHistoryManager manager = new ActionHistoryManager(1);
        manager.performAction("FIRST");
        manager.performAction("SECOND");

        assertEquals(1, manager.getHistorySize());
        assertEquals(List.of("SECOND"), manager.getHistory());
        assertEquals("SECOND", manager.undo());
        assertNull(manager.undo());
    }

    @Test
    void testGetHistoryOrderAndImmutability() {
        ActionHistoryManager manager = new ActionHistoryManager(5);
        assertTrue(manager.getHistory().isEmpty());

        manager.performAction("FIRST");
        manager.performAction("SECOND");
        manager.performAction("THIRD");

        List<String> snapshot = manager.getHistory();
        assertEquals(List.of("THIRD", "SECOND", "FIRST"), snapshot);

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("HACK"));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(0));
        assertEquals(3, manager.getHistorySize());
    }

    @Test
    void testClear() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        manager.performAction("ACTION_1");
        manager.performAction("ACTION_2");

        manager.clear();

        assertEquals(0, manager.getHistorySize());
        assertNull(manager.peekRecentAction());
        assertNull(manager.undo());
        assertTrue(manager.getHistory().isEmpty());
    }
}