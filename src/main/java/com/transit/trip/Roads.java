package com.transit.trip;

import com.transit.graph.ShortestPath;
import com.transit.graph.ShortestPath.Step;
import com.transit.model.CityMap;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Rouler sur le réseau routier (les Uber). Chaque tronçon coûte une minute simulée.
 */
public final class Roads {

    private Roads() {
    }

    // FAIT Q14 (★★★) : trouver la route par un parcours en largeur (BFS) au lieu de Dijkstra — voir docs/QUESTIONS.md
    /** @return les nœuds de {@code from} à {@code to}, les deux inclus (le réseau est connexe) */
    public static List<Integer> fastestRoute(CityMap map, int from, int to) {
        return bfsRoute(map, from, to);
    }

    /** Trouve un plus court chemin par parcours en largeur. */
    public static List<Integer> bfsRoute(CityMap map, int from, int to) {
        int[] predecessors = new int[map.nodeCount()];
        Arrays.fill(predecessors, -1);

        ArrayDeque<Integer> queue = new ArrayDeque<>();

        predecessors[from] = from;
        queue.add(from);

        while (!queue.isEmpty() && predecessors[to] == -1) {
            int current = queue.remove();

            for (int neighbor : map.neighbors(current)) {
                if (predecessors[neighbor] == -1) {
                    predecessors[neighbor] = current;
                    queue.add(neighbor);

                    if (neighbor == to) {
                        break;
                    }
                }
            }
        }

        if (predecessors[to] == -1) {
            throw new java.util.NoSuchElementException();
        }

        List<Integer> path = new ArrayList<>();
        int current = to;

        while (current != from) {
            path.add(current);
            current = predecessors[current];
        }

        path.add(from);
        Collections.reverse(path);

        return path;
    }

    public static List<Integer> dijkstraRoute(CityMap map, int from, int to) {
        return ShortestPath.find(List.of(from), n -> n == to, n -> steps(map, n)).orElseThrow().nodes();
    }

    private static List<Step<Integer>> steps(CityMap map, int node) {
        List<Step<Integer>> steps = new ArrayList<>();
        for (int next : map.neighbors(node)) {
            steps.add(new Step<>(next, 1));
        }
        return steps;
    }
}