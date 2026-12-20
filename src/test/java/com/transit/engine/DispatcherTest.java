package com.transit.engine;

import com.transit.agent.BusStops;
import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.agent.UberRequests;
import com.transit.metrics.Metrics;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import com.transit.settings.Settings;
import com.transit.trip.Fares;
import com.transit.trip.UberRide;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DispatcherTest {

    private static final Fares FARES = new Fares(350, 300, 60);
    private final CityMap map = TestMaps.street();

    private Uber uber(String id, int node) {
        return new Uber(id, map, node, new Random(1), new UberRequests(), Settings.UberDispatch.CENTRAL);
    }

    private Customer customerAt(int id, int node) {
        return new Customer(id, List.of(new UberRide(node, 0)), 0, new BusStops(), new Metrics(), FARES);
    }

    @Test
    void globalMatchingBeatsEachUberTakingItsNearestCustomer() {
        // U1 en 0 et U2 en 3 ; C1 en 2 (entre les deux) et C2 en 4 (en retrait). Si U1 prenait d'abord
        // « son » plus proche (C1, 80), U2 devrait prendre C2 : 80 + 56,6 = 136,6. Le dispatcher donne
        // C1 à U2 (40), la paire la plus courte, puis C2 à U1 (89,4) : 129,4.
        Uber u1 = uber("U1", 0);
        Uber u2 = uber("U2", 3);
        Customer c1 = customerAt(1, 2);
        Customer c2 = customerAt(2, 4);

        List<Dispatcher.Pairing> pairings = new Dispatcher(map).assign(List.of(u1, u2), List.of(c1, c2));

        assertEquals(2, pairings.size());
        assertSame(u2, pairings.get(0).uber());
        assertSame(c1, pairings.get(0).customer());
        assertSame(u1, pairings.get(1).uber());
        assertSame(c2, pairings.get(1).customer());
        assertFalse(u1.isFree());
        assertFalse(u2.isFree());
    }

    @Test
    void leavesTheExtraUberFreeWhenThereAreFewerCustomers() {
        Uber near = uber("U1", 2);
        Uber far = uber("U2", 0);
        List<Dispatcher.Pairing> pairings = new Dispatcher(map).assign(List.of(near, far), List.of(customerAt(1, 3)));

        assertEquals(1, pairings.size());
        assertSame(near, pairings.getFirst().uber());
        assertFalse(near.isFree());
        assertTrue(far.isFree());
    }
}
