Q3 — Taux d'occupation des bus

Le calcul se fait dans Snapshot.capture (sur le thread du moteur) afin d'agréger les données en un seul passage sur un état cohérent, puis de publier un Snapshot immuable vers l'interface Swing (StudentPanel). Calculer dans l'UI exposerait à des lectures concurrentes ou incohérentes pendant un tick et couplerait l'affichage à la logique métier. L'agrégation somme des passagers ÷ somme des places pondère chaque bus par sa capacité réelle (taux d'occupation global de la flotte), contrairement à la moyenne des ratios individuels qui donnerait le même poids à un minibus et à un bus de 40 places. Ces deux calculs ne donnent donc pas le même résultat dès que les capacités ou remplissages diffèrent (et un garde-fou évite la division entière ou la division par zéro si la flotte de bus est vide).

Q6 — Premier arrivé, premier servi (nearest vs fifo)

Comparaison sur flotte-uber après 10 h simulées : (à remplir avec tes relevés exacts du panneau) — Attente moyenne : nearest = ... min vs fifo = ... min ; Plus longue attente : nearest = ... min vs fifo = ... min. En règle générale, nearest réduit le trajet à vide et donc l'attente moyenne, tandis que fifo limite les attentes extrêmes des clients éloignés au prix d'une moyenne souvent plus élevée.

Complexité pour un Uber libre :nearest : parcours/recherche du client le plus proche en $O(n)$ (ou $O(n \log n)$ si tri/structure dédiée) sur les $n$ demandes candidates.fifo : consultation/retrait en tête de ArrayDeque en $O(1)$ amorti (avec reconstruction/tri de la file à chaque tick en $O(n \log n)$ si UberRequests est rebâti à partir de waitingSince()).

Choix de file : reconstruire/ordonner la file à chaque tick selon waitingSince() (avec tryClaim() côté Uber) évite de garder des références périmées ou déjà prises d'un tick à l'autre.


Q11 - Journal des événements


Avec ArrayList en ×16 : remplacer ConcurrentLinkedQueue par une ArrayList non synchronisée en vitesse ×16 provoque des courses de données entre threads producteurs (écritures concurrentes sur le même tableau/taille) : perte d'événements, entrées null, ArrayIndexOutOfBoundsException ou ConcurrentModificationException lors des lectures/itérations.

Pourquoi ArrayDeque reste non thread-safe sans verrou : elle est strictement confinée au thread du moteur (consommateur unique lors de drain()), tandis que les threads clients n'écrivent que dans la ConcurrentLinkedQueue via offer, puis Snapshot transporte une liste immuable vers StudentPanel.