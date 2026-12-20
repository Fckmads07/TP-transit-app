package com.transit.agent;

import com.transit.engine.EventLog;
import com.transit.metrics.Metrics;
import com.transit.trip.BusRide;
import com.transit.trip.Fares;
import com.transit.trip.Ride;
import com.transit.trip.UberRide;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Agent réactif qui suit un trajet composé de courses ({@link Ride}).
 */
public final class Customer implements Agent {

    public enum State {
        WAITING,
        /** Réservé par un Uber qui est en route. */
        ASSIGNED,
        IN_TRANSIT,
        ARRIVED
    }

    private final int id;
    private final List<Ride> trip;
    private final long spawnTick;
    private final BusStops stops;
    private final Metrics metrics;
    private final Fares fares;
    private final EventLog eventLog;

    private final AtomicReference<State> state = new AtomicReference<>(State.WAITING);
    private int rideIndex;
    private long waitingSince;
    private long uberPickupTick;
    private boolean busFarePaid;
    private long paidCents;
    private Bus bus;

    /** @param trip non vide, chaque course partant de là où la précédente se termine */
    public Customer(int id, List<? extends Ride> trip, long spawnTick, BusStops stops, Metrics metrics, Fares fares) {
        this(id, trip, spawnTick, stops, metrics, fares, null);
    }

    public Customer(int id, List<? extends Ride> trip, long spawnTick, BusStops stops, Metrics metrics, Fares fares,
                    EventLog eventLog) {
        if (trip.isEmpty()) {
            throw new IllegalArgumentException("Customer " + id + " has nowhere to go");
        }
        this.id = id;
        this.trip = List.<Ride>copyOf(trip);
        this.spawnTick = spawnTick;
        this.waitingSince = spawnTick;
        this.stops = stops;
        this.metrics = metrics;
        this.fares = fares;
        this.eventLog = eventLog;
    }

    @Override
    public void update(long currentTick) {
        getOffIfArrived(currentTick);
        boardIfPossible(currentTick);
    }

    /** Premier temps : un client en bus descend s'il est arrivé au dernier arrêt de sa course. */
    public void getOffIfArrived(long currentTick) {
        if (state() == State.IN_TRANSIT && currentRide() instanceof BusRide ride) {
            getOffAtLastStop(ride, currentTick);
        }
    }

    /** Second temps : un client qui attend un bus essaie de monter (les courses Uber sont pilotées par l'Uber). */
    public void boardIfPossible(long currentTick) {
        if (state() == State.WAITING && currentRide() instanceof BusRide ride) {
            tryToBoard(ride, currentTick);
        }
    }

    private void tryToBoard(BusRide ride, long currentTick) {
        for (Bus candidate : stops.dwellingAt(ride.from())) {
            if (candidate.line().number() == ride.line() && candidate.isHeadingTo(ride.to()) && candidate.tryBoard()) {
                bus = candidate;
                setState(State.IN_TRANSIT);
                metrics.recordBoarding(currentTick - waitingSince);
                payBusFareOnce();
                publishEvent(currentTick, "client " + id + " monte dans le " + candidate.id());
                return;
            }
        }
    }

    private void getOffAtLastStop(BusRide ride, long currentTick) {
        if (bus.isAtStop() && bus.currentNode() == ride.to()) {
            bus.alight();
            bus = null;
            finishRide(currentTick);
        }
    }

    public boolean tryClaim() {
        if (!(currentRide() instanceof UberRide)) {
            return false;
        }
        return state.compareAndSet(State.WAITING, State.ASSIGNED);
    }

    void pickedUp(long currentTick) {
        setState(State.IN_TRANSIT);
        uberPickupTick = currentTick;
        metrics.recordBoarding(currentTick - waitingSince);
    }

    void droppedOff(long currentTick) {
        long fare = fares.uberRideCents(currentTick - uberPickupTick);
        paidCents += fare;
        metrics.recordUberFare(fare);
        finishRide(currentTick);
    }

    private void payBusFareOnce() {
        if (!busFarePaid) {
            busFarePaid = true;
            paidCents += fares.busTripCents();
            metrics.recordBusFare(fares.busTripCents());
        }
    }

    private void finishRide(long currentTick) {
        if (rideIndex == trip.size() - 1) {
            setState(State.ARRIVED);
            metrics.recordDelivery(currentTick - spawnTick, paidCents);
            publishEvent(currentTick, "client " + id + " arrive à destination");
        } else {
            int stopId = currentRide().to();
            rideIndex++;
            waitingSince = currentTick;
            setState(State.WAITING);
            metrics.recordTransfer();
            publishEvent(currentTick, "client " + id + " change de ligne à l'arrêt " + stopId);
        }
    }

    private void publishEvent(long tick, String text) {
        if (eventLog != null) {
            eventLog.publish(new EventLog.Event(tick, text));
        }
    }

    private void setState(State next) {
        state.set(next);
    }

    public State state() {
        return state.get();
    }

    public Ride currentRide() {
        return trip.get(rideIndex);
    }

    public boolean isWaiting() {
        State s = state();
        return s == State.WAITING || s == State.ASSIGNED;
    }

    public long waitingSince() {
        return waitingSince;
    }

    public long paidCents() {
        return paidCents;
    }

    public int id() {
        return id;
    }

    public List<Ride> trip() {
        return trip;
    }
}