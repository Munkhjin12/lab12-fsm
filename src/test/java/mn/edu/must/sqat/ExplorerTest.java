package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private record Event(String name, Consumer<GumballMachine> action) {}

    private static final List<Event> EVENTS = List.of(
            new Event("insertCoin", GumballMachine::insertCoin),
            new Event("ejectCoin", GumballMachine::ejectCoin),
            new Event("turnCrank", GumballMachine::turnCrank),
            new Event("refill(2)", machine -> machine.refill(2))
    );

    @Test
    void checksInvariantsForAllSequencesUpToDepthFive() {
        int[] initialStocks = {0, 1, 3};
        int checked = 0;
        int violations = 0;
        String shortest = null;

        for (int depth = 0, count = 1; depth <= 5; depth++, count *= EVENTS.size()) {
            for (int stock : initialStocks) {
                for (int sequence = 0; sequence < count; sequence++) {
                    GumballMachine machine = new GumballMachine(stock);
                    List<String> actions = new ArrayList<>(depth);
                    // Each base-four digit chooses one event, including leading zeroes.
                    int digits = sequence;
                    for (int step = 0; step < depth; step++) {
                        Event event = EVENTS.get(digits % EVENTS.size());
                        event.action().accept(machine);
                        actions.add(event.name());
                        digits /= EVENTS.size();
                    }

                    checked++;
                    List<String> broken = brokenInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initial=" + stock + ", events=" + actions + ", invariants=" + broken;
                        }
                    }
                }
            }
        }

        System.out.println("Sequences checked: " + checked);
        System.out.println("Sequences with violations: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked, "Every sequence, including the empty sequence, must be visited");
        assertEquals(0, violations, "Counterexample: " + shortest);
    }

    private static List<String> brokenInvariants(GumballMachine machine) {
        List<String> broken = new ArrayList<>(3);
        if (machine.getGumballs() < 0) {
            broken.add("I1");
        }
        if ((machine.getState() == SOLD_OUT) != (machine.getGumballs() == 0)) {
            broken.add("I2");
        }
        if (machine.hasCoin() != (machine.getState() == READY)) {
            broken.add("I3");
        }
        return broken;
    }
}
