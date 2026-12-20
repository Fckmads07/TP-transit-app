package com.transit.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Journal d'événements entre les producteurs (threads parallèles des clients) et le consommateur unique
 * (thread du moteur pendant la phase de bilan).
 */
public final class EventLog {

    public static final int MAX_RECENT_EVENTS = 10;

    public record Event(long tick, String text) {
    }

    private final ConcurrentLinkedQueue<Event> queue = new ConcurrentLinkedQueue<>();
    private final Deque<Event> recent = new ArrayDeque<>(MAX_RECENT_EVENTS);

    /** Publie un événement depuis n'importe quel thread sans verrou. */
    public void publish(Event event) {
        queue.offer(event);
    }

    /**
     * Vide la file concurrente et conserve les 10 événements les plus récents.
     * À appeler uniquement sur le thread du moteur (phase de bilan).
     */
    public List<Event> drain() {
        Event event;
        while ((event = queue.poll()) != null) {
            if (recent.size() == MAX_RECENT_EVENTS) {
                recent.removeFirst();
            }
            recent.addLast(event);
        }
        List<Event> newestFirst = new ArrayList<>(recent.size());
        recent.descendingIterator().forEachRemaining(newestFirst::add);
        return List.copyOf(newestFirst);
    }
}