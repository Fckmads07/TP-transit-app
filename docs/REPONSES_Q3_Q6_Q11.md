Q3 — Taux d'occupation des bus

Le calcul se fait dans Snapshot.capture (sur le thread du moteur) afin d'agréger les données en un seul passage sur un état cohérent, puis de publier un Snapshot immuable vers l'interface Swing (StudentPanel). Calculer dans l'UI exposerait à des lectures concurrentes ou incohérentes pendant un tick et couplerait l'affichage à la logique métier. L'agrégation somme des passagers ÷ somme des places pondère chaque bus par sa capacité réelle (taux d'occupation global de la flotte), contrairement à la moyenne des ratios individuels qui donnerait le même poids à un minibus et à un bus de 40 places. Ces deux calculs ne donnent donc pas le même résultat dès que les capacités ou remplissages diffèrent (et un garde-fou évite la division entière ou la division par zéro si la flotte de bus est vide).

Q6 — Premier arrivé, premier servi (nearest vs fifo)

**Comparaison sur `flotte-uber` après ~10 h simulées (impact de `fleet.ubers` avec `offNetworkShare = 0.6`) :**

| `fleet.ubers` | Heure simulée (Tick) | File d'attente Uber | Plus longue attente | Attente moyenne à l'arrêt | Trajet porte-à-porte | Recettes Uber (courses) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **5** | J1 16:40 (6409) | 144 clients | 620 min | 57,6 min | 126,4 min | 1 918,20 $ (93) |
| **8** | J1 16:22 (6220) | 96 clients | 550 min | 55,8 min | 119,3 min | 2 902,00 $ (150) |
| **10** | J1 17:18 (6785) | 58 clients | 487 min | 49,8 min | 104,7 min | 3 831,60 $ (191) |
| **12** | J1 17:09 (6698) | 26 clients | 457 min | 37,5 min | 83,9 min | 4 095,00 $ (206) |

*Observation :* Avec 5, 8 et 10 Uber, la file d'attente reste fortement saturée (144 → 96 → 58 clients). À partir de **12 Uber**, la file chute nettement à **26 clients** (et l'attente moyenne passe de 57,6 min à 37,5 min) : la flotte commence enfin à absorber la demande hors réseau sans accumulation explosive.

*Comparaison de la stratégie de dispatch (`nearest` vs `fifo`) :* En règle générale, `nearest` réduit le trajet à vide et donc l'attente moyenne, tandis que `fifo` limite les attentes extrêmes des clients éloignés au prix d'une moyenne souvent plus élevée.

**Complexité pour un Uber libre :**
- `nearest` : parcours/recherche du client le plus proche en $O(n)$ (ou $O(n \log n)$ si tri/structure dédiée) sur les $n$ demandes candidates.
- `fifo` : consultation/retrait en tête de `ArrayDeque` en $O(1)$ amorti (avec reconstruction/tri de la file à chaque tick en $O(n \log n)$ si `UberRequests` est rebâti à partir de `waitingSince()`).

**Choix de file :** reconstruire/ordonner la file à chaque tick selon `waitingSince()` (avec `tryClaim()` côté Uber) évite de garder des références périmées ou déjà prises d'un tick à l'autre.
```[cite: 4, 5, 6, 7]

Q11 - Journal des événements


Avec ArrayList en ×16 : remplacer ConcurrentLinkedQueue par une ArrayList non synchronisée en vitesse ×16 provoque des courses de données entre threads producteurs (écritures concurrentes sur le même tableau/taille) : perte d'événements, entrées null, ArrayIndexOutOfBoundsException ou ConcurrentModificationException lors des lectures/itérations.

Pourquoi ArrayDeque reste non thread-safe sans verrou : elle est strictement confinée au thread du moteur (consommateur unique lors de drain()), tandis que les threads clients n'écrivent que dans la ConcurrentLinkedQueue via offer, puis Snapshot transporte une liste immuable vers StudentPanel.


Test unitaire — EventLogTest
- Comportement vérifié : l'enregistrement concurrent multi-threads et le renvoi des 10 derniers événements dans l'ordre chronologique inverse.
- Cas limite couvert : le dépassement de capacité (drain/overflow) sans perte d'intégrité ni exception de concurrence.
- Membre : Beni Kapaya Mudiata.

Test unitaire — SettingsTest
- Comportement vérifié : la configuration et la lecture correcte du paramètre `fleet.uberDispatch`.
- Cas limite couvert : le rejet des valeurs invalides lors de la configuration.
- Membre : Beni Kapaya Mudiata.