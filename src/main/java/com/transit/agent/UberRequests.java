package com.transit.agent;

import com.transit.trip.UberRide;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Les clients qui attendent un Uber pendant ce tick et que personne n'a encore réservés.
 *
 * <p>Reconstruit par le thread du moteur avant la phase parallèle des Uber, puis seulement lu. Plusieurs
 * Uber peuvent voir le même client : {@link Customer#tryClaim()} décide qui l'obtient.
 */
public final class UberRequests {

    private List<Customer> open = List.of();
    private Deque<Customer> fifoQueue = new ArrayDeque<>();

    // FAIT Q6 (★★) : stratégie « premier arrivé, premier servi » avec une file (ArrayDeque)
    public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        open = List.copyOf(requests);

        List<Customer> byArrival = new ArrayList<>(requests);
        byArrival.sort(Comparator.comparingLong(Customer::waitingSince).thenComparingInt(Customer::id));
        Deque<Customer> queue = new ArrayDeque<>(byArrival.size());
        for (Customer c : byArrival) {
            queue.addLast(c);
        }
        fifoQueue = queue;
    }

    public List<Customer> open() {
        return open;
    }

    /** Retourne les demandes triées FIFO (du plus ancien au plus récent) pour la phase parallèle. */
    public List<Customer> fifoSnapshot() {
        return List.copyOf(fifoQueue);
    }
}