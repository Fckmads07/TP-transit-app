# Réponses théoriques — Q5, Q10 et Q14

**Membre : Lesly Amanda Tchouanmo Woudji**

## Q5 — Statistiques du graphe

La liste d'adjacence économise de la mémoire, car elle stocke uniquement les connexions existantes. Pour 811 nœuds et environ 900 arêtes, la matrice nécessite 657 721 cases, tandis que la liste stocke environ 1 800 voisins, puisque chaque arête est enregistrée dans les deux sens. La complexité spatiale est de O(V + E) pour la liste, contre O(V²) pour la matrice. Le calcul des statistiques prend O(V) en temps.

## Q10 — Zone desservie autour d'un arrêt

Le BFS utilise une file ArrayDeque selon le principe FIFO, premier entré, premier sorti. Les nœuds les plus proches sont donc visités en premier. Chaque nœud est ajouté une seule fois, car sa distance est enregistrée dès son ajout. La complexité temporelle est de O(V + E) et la complexité spatiale est de O(V). V représente le nombre de nœuds et E le nombre de tronçons.

## Q14 — Remplacement de Dijkstra par le BFS pour les Uber

Le BFS utilise une file ArrayDeque et trouve le chemin ayant le moins de tronçons. Il garantit le chemin le moins coûteux lorsque toutes les arêtes ont le même coût. Par exemple, si A → C coûte 10 minutes et A → B → C coûte 2 minutes, le BFS choisira A → C. Sa complexité temporelle est de O(V + E), contre O((V + E) log V) pour Dijkstra. En mémoire, le BFS utilise O(V) et Dijkstra peut utiliser O(V + E). Pour 1 000 trajets aléatoires identiques, le BFS a pris 70,95 ms contre 471,78 ms pour Dijkstra.

## Test unitaire — ServiceAreaTest

- **Comportement vérifié :** le calcul du nombre d'intersections accessibles depuis un arrêt.
- **Cas limite couvert :** lorsque K = 0, seule l'intersection de départ est comptée.
- **Membre :** Lesly Amanda Tchouanmo Woudji.
