package com.transit.engine;

import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.model.CityMap;
import com.transit.model.Node;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Le dispatcher central des Uber (Q12) : il apparie les Uber libres et les clients en attente
 * d'un seul coup, en commençant par les paires les plus proches (appariement glouton).
 *
 * <p>Thread du moteur seulement, avant la phase parallèle des Uber.
 */
public final class Dispatcher {

    /** Un Uber libre, un client en attente, et la distance à vol d'oiseau qui les sépare. */
    public record Pairing(Uber uber, Customer customer, double distance) {
    }

    private final CityMap map;

    public Dispatcher(CityMap map) {
        this.map = map;
    }

    /**
     * Attribue un client à chaque Uber libre, tant qu'il reste des clients.
     *
     * @return les paires attribuées, de la plus courte à la plus longue
     */
    public List<Pairing> assign(List<Uber> ubers, List<Customer> requests) {
        PriorityQueue<Pairing> queue = new PriorityQueue<>(Comparator
                .comparingDouble(Pairing::distance)
                .thenComparing(p -> p.uber().id())
                .thenComparingInt(p -> p.customer().id()));
        for (Uber uber : ubers) {
            if (uber.isFree()) {
                Node here = map.node(uber.currentNode());
                for (Customer customer : requests) {
                    queue.add(new Pairing(uber, customer, here.distanceTo(map.node(customer.currentRide().from()))));
                }
            }
        }

        List<Pairing> assigned = new ArrayList<>();
        Set<Uber> usedUbers = new HashSet<>();
        Set<Customer> usedCustomers = new HashSet<>();
        while (!queue.isEmpty()) {
            Pairing pairing = queue.poll();
            if (usedUbers.contains(pairing.uber()) || usedCustomers.contains(pairing.customer())) {
                continue; // l'Uber ou le client a déjà été attribué à une paire plus courte
            }
            if (pairing.uber().assign(pairing.customer())) {
                usedUbers.add(pairing.uber());
                usedCustomers.add(pairing.customer());
                assigned.add(pairing);
            }
        }
        return assigned;
    }
}
