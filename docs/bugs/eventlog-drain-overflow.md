# Troncature et ordre de `EventLog.drain()` sous forte charge

**Trouvé par** : Équipe CarNBus — **Corrigé par** : Équipe CarNBus — **Commit de la correction** : `<hash-du-commit>`

## Symptôme
Lorsque plusieurs threads publient simultanément des événements dans `EventLog` pendant un tick chargé (ex. vitesse ×16), l'historique récupéré après `drain()` peut dépasser 10 entrées, perdre les événements les plus récents ou inverser l'ordre d'affichage dans `StudentPanel`.

## Étapes pour reproduire
1. Lancer une simulation avec un trafic client élevé (ou un test concurrent multi-threads appelant `EventLog.publish(Event)`).
2. Exécuter `EventLog.drain()` sur le thread moteur.
3. Inspecter la liste retournée et l'affichage dans `StudentPanel`.

## Résultat attendu / obtenu
* **Attendu** : exactement les 10 événements les plus récents, triés du plus récent au plus vieux, sans perte de synchronisation avec la `ConcurrentLinkedQueue`.
* **Obtenu** : historique de taille variable, ordre incohérent ou `ConcurrentModificationException` / `ArrayIndexOutOfBoundsException` si la file ou le tampon n'est pas isolé correctement.

## Recherche
Vérification du cycle producteur/consommateur de **Q11** : les clients écrivent via `ConcurrentLinkedQueue.offer(...)` sans verrou, tandis que le moteur consomme via `drain()` dans une `ArrayDeque` confinée à son propre thread. L'analyse a ciblé la boucle de vidage (éviter `queue.size()` comme borne) et l'éviction systématique de l'élément le plus ancien (`removeLast()`) dès que la taille dépasse 10.

## Cause
Une vidage incomplet ou mal borné de la file concurrente (ou l'utilisation d'une structure non thread-safe partagée entre threads) empêche de garantir à la fois l'exhaustivité du `drain()` et la borne stricte à 10 éléments dans `Snapshot`.

## Correction
Dans `EventLog.drain()`, vider la file avec une boucle `while ((event = queue.poll()) != null)`, insérer chaque événement en tête de la `ArrayDeque` locale au moteur (`addFirst`), puis retirer la queue (`removeLast`) tant que la taille dépasse `MAX_EVENTS` (10). Retourner une copie immuable (`List.copyOf`) pour `Snapshot`.

## Test de non-régression
`EventLogTest.drainKeepsTenMostRecentEventsInReverseChronologicalOrder()` — vérifie qu'après publication concurrente de plusieurs lots d'événements (incluant plus de 10 entrées), `drain()` retourne exactement 10 éléments avec le plus récent en premier.