package org.patryk3211.electricity;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.patryk3211.powergrid.electricity.sim.node.VoltageSourceCoupling;

public class GroundReferenceTest extends TestHelper {
    @Test
    void updateGroundAtSecondEndpoint() {
        checkGroundResistance(false);
    }

    @Test
    void updateGroundAtFirstEndpoint() {
        checkGroundResistance(true);
    }

    private void checkGroundResistance(boolean groundFirst) {
        var Net = new Network();

        try {
            var N1 = Net.N();
            Net.network.addNode(new VoltageSourceCoupling(N1, null, 1f, 5f));
            var Load = groundFirst ? Net.W(4, null, N1) : Net.W(4, N1, null);

            Net.calculate();

            Assertions.assertEquals(4, N1.getVoltage(), 1e-6, "Grounded load has incorrect voltage");

            Load.setResistance(9);
            Net.calculate();

            Assertions.assertEquals(4.5, N1.getVoltage(), 1e-6, "Grounded load voltage is incorrect after resistance change");

            Load.remove();
            Net.calculate();

            Assertions.assertEquals(5, N1.getVoltage(), 1e-6, "Node voltage is incorrect after removing grounded load");

            Net.network.addWire(Load);
            Net.calculate();

            Assertions.assertEquals(4.5, N1.getVoltage(), 1e-6, "Grounded load voltage is incorrect after adding it again");
        } finally {
            Net.network.cleanup();
        }
    }

    @Test
    void addAndRemoveOnlyExplicitGround() {
        var Net = new Network(true);

        try {
            var N1 = Net.N();
            var N2 = Net.N();
            Net.network.addNode(new VoltageSourceCoupling(N1, N2, 1f, 5f));

            Net.calculate();

            Assertions.assertEquals(0, N2.getVoltage(), 1e-6, "Floating network has incorrect automatic reference");

            var Ground = Net.W(10, N1, null);
            Net.calculate();

            Assertions.assertEquals(0, N1.getVoltage(), 1e-6, "Explicit ground did not replace the automatic reference");
            Assertions.assertEquals(-5, N2.getVoltage(), 1e-6, "Voltage source has incorrect voltage with explicit ground");

            Ground.remove();
            Net.calculate();

            Assertions.assertEquals(0, N2.getVoltage(), 1e-6, "Automatic reference was not restored after removing ground");
            Assertions.assertEquals(5, N1.getVoltage(), 1e-6, "Voltage source has incorrect voltage after removing ground");
        } finally {
            Net.network.cleanup();
        }
    }
}
