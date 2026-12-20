# Réponses Q2, Q7 et Q12

Membre : Madhav Ramdin.

## Q2 (★) — Les clients par ligne

Structure : une `HashMap<Integer, Integer>` (numéro de ligne → nombre de clients), remplie dans `Snapshot.capture` avec `merge(ligne, 1, Integer::sum)`, pendant le seul parcours des clients. Les clients qui attendent un Uber ne comptent pas. Elle est copiée avec `Map.copyOf`, donc immuable, avant d'aller dans le `Snapshot`.

Pourquoi : le comptage se fait sur le thread du moteur, et l'interface lit seulement le `Snapshot`. `StudentPanel` trie les lignes par numéro avec un `TreeMap` au moment de l'affichage. Une ligne sans client en attente n'apparaît pas.

Complexité : le comptage est O(n) en temps pour n clients (chaque `merge` est O(1) en moyenne), et O(L) en mémoire pour L lignes. Un `TreeMap` donnerait directement un affichage trié, mais chaque insertion coûterait O(log L) au lieu de O(1). Ici L est petit, mais on trie seulement à l'affichage.

## Q7 (★★) — Mémoriser les itinéraires

Structure : un cache `Map<StopPair, List<BusRide>>` dans `TripPlanner`, avec `record StopPair(int origin, int destination)` comme clé. `planByBus` appelle `computeIfAbsent` : si le trajet existe, il est renvoyé ; sinon Dijkstra le calcule, il est mémorisé (copie immuable avec `List.copyOf`), puis renvoyé. Un `record` a un bon `equals`/`hashCode` sur ses valeurs, ce qu'un `int[]` n'a pas.

Combien de paires : au plus 51 × 51 = 2601 (51 arrêts dans la ville par défaut), et en pratique 51 × 50 = 2550 car « même arrêt » est refusé avant le cache. Mémoire : environ 2550 listes de quelques courses, donc quelques centaines de Ko au plus.

Thread-safe : oui, il le faut. `planByBus` est appelé par les clients pendant la phase parallèle, donc par plusieurs threads. J'utilise un `ConcurrentHashMap`. Deux threads peuvent calculer la même paire en même temps, mais le résultat est identique, donc c'est sans danger.

Alternative : une `HashMap` ordinaire serait un peu plus rapide, mais elle n'est pas sûre quand plusieurs threads l'utilisent ; sans cache, chaque appel relance Dijkstra. Le `ConcurrentHashMap` est le bon compromis ici.

Complexité : un appel mémorisé est O(1) ; un nouveau calcul reste le coût de Dijkstra.

Mesure (10 000 paires d'arrêts au hasard, ville par défaut, deux essais chacun) :
- Avant (sans cache) : environ 256 à 281 ms.
- Après (avec cache) : environ 141 à 150 ms.

Le gain est d'environ 1,8 fois. Il reste modeste parce que Dijkstra est déjà rapide sur ce petit graphe. Sur 10 000 appels, la plupart des 2550 paires ne sont calculées qu'une fois.

## Q12 (★★★) — Un dispatcher central

Structure : une `PriorityQueue<Pairing>` dans la nouvelle classe `engine/Dispatcher`, avec `record Pairing(Uber uber, Customer customer, double distance)`, triée de la distance la plus courte à la plus longue. À chaque tick, on y met toutes les paires (Uber libre, client en attente), puis on retire les paires une à une. Si l'Uber et le client ne sont pas déjà utilisés (deux `HashSet`), `Uber.assign(client)` leur attribue la course ; sinon on saute la paire. C'est un appariement glouton. Il s'active avec `fleet.uberDispatch = central` (scénario `flotte-uber-central`) ; `nearest` reste le mode par défaut.

En quoi c'est meilleur : exemple avec 2 Uber (U1 en 0, U2 en 3) et 2 clients (C1 en 2, C2 en 4). Si chaque Uber prend son plus proche client à tour de rôle, U1 prend C1 (80) et U2 doit prendre C2 (56,6) : total 136,6. Le dispatcher voit que la paire la plus courte est (U2, C1) à 40, puis donne C2 à U1 (89,4) : total 129,4. Le test `DispatcherTest` vérifie ce cas.

Complexité : pour U Uber libres et C clients, il y a U × C paires. Construire la file coûte O(U·C·log(U·C)) en temps, et O(U·C) en mémoire. Avec beaucoup de clients, on pourrait se limiter aux k plus proches de chaque Uber.

Affichage : la ligne « Dispatcher : N attributions » apparaît dans la boîte « Vos fonctionnalités » en mode `central`.

Deux Uber peuvent-ils encore viser le même client ? Non en mode `central` : le dispatcher tourne sur le seul thread du moteur, avant la phase parallèle, et chaque client n'est attribué qu'une fois. `tryClaim()` n'est alors plus indispensable pour éviter les doublons, mais on le garde, parce qu'il protège `Uber.assign` et que les modes `nearest` et `fifo` (phase parallèle) en ont encore besoin.

## Test unitaire — MovementTest

- Comportement vérifié : à l'arrêt, `previousX()` et `previousY()` sont égaux à `x()` et `y()` après quelques `step()`.
- Cas limite couvert : un véhicule qui ne roule pas (aucun `headTo`), donc l'interpolation ne doit pas décaler la position précédente.
- Membre : Madhav Ramdin.
