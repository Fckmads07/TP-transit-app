# Réponses — Expérimenter (SIMULATION.md)

L'équipe s'est partagé les scénarios :

- **Beni Kapaya Mudiata** : `gros-bus`, `plus-de-bus`, `sans-uber`, `stress-test` (section 1 plus bas)
  et `flotte-uber` (dans `REPONSES_Q3_Q6_Q11.md`, question Q6).
- **Madhav Ramdin** : `defaut`, `correspondances-cheres`, `terminus-populaires`, `ville-dense`,
  `grande-ville` et le scénario créé par l'équipe, `flotte-uber-central` (section 2).

Les deux parties n'ont pas été mesurées de la même façon : Beni a relevé les chiffres dans la fenêtre,
entre 17:13 et 19:00, et Madhav sans la fenêtre, à 16:00 pile. Leurs chiffres ne se comparent donc qu'à
peu près.

## 1. Partie de Beni Kapaya Mudiata

Relevés dans la fenêtre de la simulation.

| Scénario | Heure (Tick) | En attente | En transit | Arrivés | Attente moy. / Porte-à-porte | Bus FULL | Recettes Bus / Uber | File Uber | Rythme moteur |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| `gros-bus` | J1 17:13 (6735) | 22 | 20 | 378 / 420 | 24,0 / 66,7 min | 0 | 1 218,00 $ / 1 141,80 $ | 3 | 50,9 ticks/s (visé 320) |
| `plus-de-bus` | J1 17:13 (6731) | 13 | 22 | 380 / 415 | 13,2 / 67,5 min | 0 | 1 211,00 $ / 1 108,80 $ | 3 | 112,8 ticks/s |
| `sans-uber` | J1 17:20 (6804) | 39 | 27 | 341 / 407 | 29,9 / 104,8 min | 1 | 1 361,50 $ / 0,00 $ | 0 | 0,0 ticks/s |
| `stress-test` | J1 19:00 (7006) | 1 147 | 632 | 8 608 / 10 387 | 14,8 / 84,5 min | 0 | 30 607,50 $ / 17 953,20 $ | 891 | 143,6 ticks/s |

**Observations**

- `plus-de-bus` contre `gros-bus` : à volume d'arrivées presque identique (380 contre 378), la
  fréquence plus élevée réduit l'attente moyenne à l'arrêt (13,2 min contre 24,0 min), pour un
  porte-à-porte très proche.
- `sans-uber` : sans Uber, le prix moyen tombe à 3,50 $, mais l'attente moyenne monte à 29,9 min et le
  porte-à-porte à 104,8 min (avec 1 bus FULL).
- `stress-test` : le moteur n'atteint pas sa cible en ×16 (143,6 ticks/s) et la file Uber s'accumule
  fortement (891 clients).
- `flotte-uber` : voir `REPONSES_Q3_Q6_Q11.md`, question Q6.

**Compléments ajoutés par Madhav Ramdin** (mesurés sans la fenêtre, à 16:00, voir la méthode en
section 2) :

- **gros-bus — capacité minimale et recettes.** Capacité testée sur la ville par défaut :

  | Places par bus | Attente moyenne | En attente (bus) | Occupation moyenne | Recettes bus |
  |----------------|-----------------|------------------|--------------------|--------------|
  | 5 | 29,5 min | 35 | 16 % | 1 060,50 $ |
  | 8 | 23,3 min | 34 | 12 % | 1 001,00 $ |
  | 12 | 24,3 min | 24 | 9 % | 1 071,00 $ |
  | 20 | 24,8 min | 26 | 5 % | 1 064,00 $ |
  | 40 | 23,6 min | 26 | 2 % | 1 071,00 $ |

  La capacité minimale qui stabilise l'attente est d'environ **8 places** : au-delà, l'attente reste
  ≈ 24 min (les écarts sont dans la marge de variabilité). Les **recettes bus ne changent pas**
  (≈ 1 000 à 1 070 $), parce que le nombre de clients ne dépend pas de la taille des bus. Des bus de
  40 places remplis à 2 % coûtent plus cher pour les mêmes recettes : ce n'est pas un bon investissement.
- **stress-test — ce qui ralentit.** Chaque Uber libre appelle `Uber.claimNearestRequest`, qui **trie
  toutes les demandes ouvertes** par distance (O(n log n) pour n demandes). Avec 40 Uber et une file de
  plusieurs centaines de clients, ce tri est refait à chaque tick par chaque Uber libre : le travail
  grossit avec la file. Sans la fenêtre, le calcul tombe à ≈ 2 800 ticks/s, contre ≈ 8 000 pour les
  autres scénarios.
- **stress-test — la mémoire.** Elle n'a pas été mesurée. Mais chaque client en attente reste dans la
  liste `customers` de la simulation, donc la mémoire grossit avec la file (891 clients en attente d'un
  Uber dans le relevé de Beni).
- **sans-uber — rythme du moteur.** Le relevé de 0,0 ticks/s correspond probablement à une simulation
  en pause. Remesuré **dans la fenêtre**, en ×16, de 06:00 à 16:00 : **≈ 320 ticks/s**, soit le rythme
  visé (20 × 16) ; le moteur tient. (Sans la fenêtre, le calcul seul atteint ≈ 8 700 ticks/s.) Mesure
  faite sur l'ordinateur de Madhav : le rythme dépend de la machine.

## 2. Partie de Madhav Ramdin

### Comment les chiffres ont été obtenus

L'horloge du tableau de bord commence à **06:00** (`DashboardPanel.START_HOUR`). Chaque scénario a donc
tourné **10 heures simulées** (6 000 ticks) pour arriver à **16:00**, avec sa graine par défaut, en
appelant `Simulation.tick()` sans la fenêtre. Les chiffres sont ceux du `Snapshot` à 16:00.

- **En attente (bus / Uber)** : clients qui attendent à 16:00, comptés selon `CustomerView.mode()`.
- **Bus FULL** : bus pleins à l'instant 16:00 (un chiffre instantané, souvent 0).
- **Prix moyen d'un trajet** : `Metrics.averageTripPriceCents()`, sur les trajets terminés.
- **Rythme du moteur en ×16** : il faut 20 × 16 = **320 ticks/s**. La colonne donne les ticks par
  seconde atteints par le **calcul seul**, sans dessiner la fenêtre. Ce n'est donc pas le rythme affiché
  par la fenêtre : Beni, qui a mesuré dans la fenêtre, obtient beaucoup moins (≈ 50 à 145 ticks/s). La
  différence vient du dessin de la carte. (Le premier scénario lancé est plus lent : la JVM chauffe.)

**Variabilité** : avec la même graine, trois exécutions du scénario par défaut donnent une attente
moyenne de **27,8 / 28,8 / 28,4 min** et **328 / 326 / 332** trajets terminés. Les phases parallèles
(`parallelStream`) changent l'ordre des montées. Un écart de moins d'environ 4 % entre deux scénarios
n'est donc pas significatif.

### Fiche d'expérience

| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 (calcul seul) |
|----------|---------------|-------------------------|----------|-----------------|----------------------|------------------------|---------------------------------------|
| defaut | 16:00 | 35 / 2 | 0 | 27,8 min | 90,0 min | 6,44 $ | ≈ 5 400 ticks/s (1er lancé) |
| correspondances-cheres | 16:00 | 29 / 2 | 0 | 28,4 min | 91,4 min | 5,73 $ | ≈ 8 600 ticks/s |
| terminus-populaires | 16:00 | 36 / 2 | 0 | 29,5 min | 93,0 min | 6,45 $ | ≈ 8 900 ticks/s |
| ville-dense | 16:00 | 38 / 0 | 1 | 26,9 min | 89,4 min | 6,13 $ | ≈ 8 600 ticks/s |
| grande-ville | 16:00 | 81 / 6 | 0 | 26,1 min | 99,6 min | 4,55 $ | ≈ 7 600 ticks/s |
| **flotte-uber-central** (créé par l'équipe) | 16:00 | 14 / 143 | 0 | 50,5 min | 112,6 min | 10,21 $ | ≈ 7 800 ticks/s |

Le scénario **`flotte-uber-central`** a été créé par l'équipe
(`src/main/resources/scenarios/flotte-uber-central.properties`) : c'est `flotte-uber` avec le
dispatcher central de Q12 (`fleet.uberDispatch = central`).

### Questions de discussion

**defaut** — Les files ne disparaissent pas : à 16:00, 35 clients attendent un bus, l'attente moyenne
est de 28 min et le trajet porte-à-porte de 90 min. Elles se forment surtout **aux correspondances** :
22 des 35 clients en attente d'un bus (63 %) sont à un arrêt de correspondance, alors que ces arrêts ne
sont que 13 sur 51 (25 %). Pourquoi : à une correspondance, les clients de deux lignes s'additionnent,
et ceux qui changent de ligne attendent une deuxième fois (371 correspondances pour 328 trajets
terminés).

**correspondances-cheres** — Avec une correspondance estimée à 30 min, les clients en font moins
(329 contre 371 par défaut) : ils choisissent des trajets plus directs. Le trajet porte-à-porte change
peu (91,4 contre 90,0 min) et la file bus baisse un peu (29 contre 35). Le *coût perçu* d'une
correspondance change les itinéraires choisis, et déplace un peu les files hors des arrêts de
correspondance (20 clients y attendent, contre 22).

**terminus-populaires** — L'occupation moyenne des bus monte à 30 % (23 % par défaut) et l'attente à
29,5 min. Nous n'avons pas mesuré l'occupation **par sens** : la fiche ne dit donc pas si les bus du
retour vers le centre sont vides. Une vraie société de transport ajouterait des départs dans le sens
chargé, ferait des services partiels (le bus fait demi-tour avant le terminus) ou des retours express.

**ville-dense** — 176 nœuds au lieu de 80 (2,2 fois plus) et 78 arrêts au lieu de 51 (mais 11
correspondances au lieu de 13). La génération prend ≈ 50 ms au lieu de ≈ 25 ms, et le rythme du calcul
ne change pas (≈ 8 600 ticks/s). Le trajet reste ≈ 89 min : les lignes sont les mêmes en nombre, donc
le service offert aux clients change peu, même si la ville a plus d'intersections.

**grande-ville** — 8 lignes, 69 arrêts, 640 places. L'attente (26,1 min) ressemble à celle de la ville
par défaut, mais il faut en moyenne **1,5 correspondance par trajet** (936 pour 628 trajets) et les bus
ne sont remplis qu'à 9 %. Elle n'est donc pas « bien desservie » pour les clients : beaucoup de places
mais des trajets en plusieurs morceaux. Pour le mesurer, on regarderait l'attente moyenne, le nombre de
correspondances par trajet, et la part des intersections à moins de K tronçons d'un arrêt (la zone
desservie de Q10).

**flotte-uber-central — stratégies Uber (Q6 et Q12)**, sur `flotte-uber` à 16:00 :

| Mode | En attente d'un Uber | Trajets terminés | Attente moyenne |
|------|----------------------|------------------|-----------------|
| nearest | 145 | 219 | 52,1 min |
| fifo | 179 | 185 | 55,5 min |
| central (Q12) | 138 | 211 | 50,4 min |

`fifo` est nettement moins bon (185 trajets) : les Uber vont chercher le plus ancien client, souvent
loin. `nearest` et `central` sont proches : la différence est dans la marge de variabilité, parce
qu'avec 5 Uber pour plus de 100 clients, il y a rarement deux Uber libres en même temps à départager.

## Limites du modèle

1. **Pas de circulation (1 tronçon = 1 minute pour tous).** Effet sur nos conclusions : dans
   `grande-ville`, ajouter des lignes et des bus ne ralentit personne ; en vrai, plus de véhicules
   ralentissent la circulation, donc le trajet de 99,6 min est sûrement optimiste. Amélioration : une
   vitesse par tronçon qui baisse avec le nombre de véhicules.
2. **Le client choisit son trajet une seule fois.** Effet : dans `defaut`, un client qui attend à une
   correspondance ne change jamais de ligne ni de mode ; l'attente aux correspondances (63 % de la file
   bus) est peut-être plus haute qu'en vrai. Amélioration : recalculer le trajet quand un bus FULL passe
   ou quand l'attente dépasse un seuil.
3. **Le mode est imposé par l'endroit (pas de choix prix/temps).** Effet : dans `flotte-uber-central`,
   on ne peut pas savoir combien de clients choisiraient un bus moins cher plutôt que d'attendre 50 min
   un Uber ; le prix moyen ne dépend que de la part hors réseau. Amélioration : un coût généralisé
   (prix + valeur du temps × durée) avec des profils de clients.
4. **Résultats qui varient d'une exécution à l'autre.** Effet : les petites différences, comme
   `nearest` contre `central`, ne sont pas fiables avec une seule exécution. Amélioration : rendre les
   phases parallèles déterministes, ou faire la moyenne de plusieurs exécutions.
