package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {

    @Test
    void startsIdleWithPositiveStock() {
        GumballMachine machine = new GumballMachine(3);

        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void startsSoldOutWithZeroStock() {
        GumballMachine machine = new GumballMachine(0);

        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void insertCoinMovesIdleToReady() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void ejectCoinIsIgnoredInIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void turnCrankIsIgnoredInIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.turnCrank());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void positiveRefillIncreasesStockInIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 5, 0);
    }

    @Test
    void insertCoinRejectsExtraCoinInReady() {
        GumballMachine machine = machineWithCoin(3);

        assertFalse(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void ejectCoinMovesReadyToIdle() {
        GumballMachine machine = machineWithCoin(3);

        assertTrue(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void turnCrankMovesReadyToIdleWhenStockRemains() {
        GumballMachine machine = machineWithCoin(2);

        assertTrue(machine.turnCrank());
        assertMachine(machine, IDLE, 1, 1);
    }

    @Test
    void turnCrankMovesReadyToSoldOutAfterLastGumball() {
        GumballMachine machine = machineWithCoin(1);

        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
    }

    @Test
    void positiveRefillIncreasesStockInReady() {
        GumballMachine machine = machineWithCoin(3);

        assertTrue(machine.refill(2));
        assertMachine(machine, READY, 5, 0);
    }

    @Test
    void insertCoinReturnsCoinInSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void ejectCoinIsIgnoredInSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void turnCrankIsIgnoredInSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void positiveRefillMovesSoldOutToIdle() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test
    void sellingLastGumballClearsCoin() {
        GumballMachine machine = new GumballMachine(1);

        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
        assertFalse(machine.hasCoin(), "selling the last gumball must clear the coin");
    }

    private static GumballMachine machineWithCoin(int gumballs) {
        GumballMachine machine = new GumballMachine(gumballs);
        assertTrue(machine.insertCoin());
        return machine;
    }

    private static void assertMachine(GumballMachine machine, GumballMachine.State state,
                                      int gumballs, int dispensed) {
        assertEquals(state, machine.getState(), "state");
        assertEquals(gumballs, machine.getGumballs(), "gumballs");
        assertEquals(dispensed, machine.getDispensed(), "dispensed");
    }
}
