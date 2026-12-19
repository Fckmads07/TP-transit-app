package com.transit.trip;

import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServiceAreaTest {

    @Test
    void zeroMinutesIncludesOnlyStartingIntersection() {
        CityMap map = TestMaps.street();

        int[] distances = ServiceArea.distancesFrom(map, 0);

        int count = ServiceArea.countReachableIntersections(map, distances, 0);

        assertEquals(1, count);
    }
}