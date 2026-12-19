package com.transit.trip;

import com.transit.model.CityMap;
import java.util.ArrayDeque;
import java.util.Arrays;

public class ServiceArea {

    public static final int K = 10;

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

    public static int busiestStop(CityMap map) {
        int maxLines = 0;
        int maxId = -1;

        for (int id : map.intersectionIds()) {
            int lines = map.linesAt(id).size();

            if (lines > maxLines) {
                maxLines = lines;
                maxId = id;
            }
        }

        return maxId;
    }

    public static int countReachableIntersections(CityMap map, int[] distances, int k) {
        int count = 0;

        for (int id : map.intersectionIds()) {
            if (distances[id] >= 0 && distances[id] <= k) {
                count++;
            }
        }

        return count;
    }
}
