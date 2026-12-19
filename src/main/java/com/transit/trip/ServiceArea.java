package com.transit.trip;

import com.transit.model.CityMap;
import java.util.ArrayDeque;
import java.util.Arrays;

public class ServiceArea {

    public static int[] distancesFrom(CityMap map, int start) {

        int[] distances = new int[map.nodeCount()];
        Arrays.fill(distances, -1);

        ArrayDeque<Integer> queue = new ArrayDeque<>();

        distances[start] = 0;
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.remove();

            for (int neighbor : map.neighbors(current)) {
                if (distances[neighbor] == -1) {
                    distances[neighbor] = distances[current] + 1;
                    queue.add(neighbor);
                }
            }
        }

        return distances;
    }
}
