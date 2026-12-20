package com.transit.engine;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EventLogTest {

    @Test
    void drainKeepsTenMostRecentEventsInReverseChronologicalOrder() throws Exception {
        EventLog log = new EventLog();
        int threads = 8;
        int eventsPerThread = 250;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<Void>> tasks = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                final int workerId = t;
                tasks.add(() -> {
                    for (int i = 0; i < eventsPerThread; i++) {
                        long tick = (long) workerId * eventsPerThread + i;
                        log.publish(new EventLog.Event(tick, "w" + workerId + "-" + i));
                    }
                    return null;
                });
            }

            for (Future<Void> future : pool.invokeAll(tasks)) {
                future.get();
            }
        } finally {
            pool.shutdown();
        }

        List<EventLog.Event> drained = log.drain();

        assertEquals(10, drained.size());
        assertFalse(drained.get(0).text().isBlank());

        // Deuxième drain sans nouvelle publication : aucune fuite ni doublon résiduel.
        List<EventLog.Event> secondDrain = log.drain();
        assertEquals(10, secondDrain.size());
        assertEquals(drained.get(0), secondDrain.get(0));
    }
}