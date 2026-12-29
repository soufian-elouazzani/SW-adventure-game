# Raider of the Lost Pyramid

**Auteurs :** ELOUAZZANI Soufian, BOUTI Chaimae

Jeu d'exploration en Java (Swing). Le raider entre dans la pyramide, se déplace de salle en salle, ramasse des objets, écoute les personnages et doit atteindre le trésor.

## Prérequis

- JDK 17 ou plus récent. La commande `javac` doit être dans le PATH (un JRE seul ne suffit pas).
- Apache Maven 3.8 ou plus récent.

Vérification :

```bash
javac -version
mvn -version
```

## Lancer le jeu

Depuis le répertoire qui contient `pom.xml` :

```bash
mvn -q compile exec:java
```

La fenêtre « Raider of the Lost Pyramid » s'ouvre. Aucun mot de passe ni fichier de configuration n'est demandé.

Tests des règles (sans ouvrir la fenêtre) :

```bash
mvn -q test
```

## La fenêtre

Le jeu s'ouvre sur un écran d'accueil : l'image de la pyramide, le titre et le bouton « Commencer le jeu ». La musique tourne en boucle pendant toute la partie. Le bouton en haut à droite, présent aussi pendant le jeu, coupe le son ou le remet.

Pendant la partie, l'image de la salle couvre toute la fenêtre. En haut à gauche : les vies. En haut à droite : le son, Inventaire et Quitter. En bas, un cadre écrit lettre par lettre : à l'entrée d'une salle, ce qui se passe, ce que dit le personnage et la description ; au début de la partie, les règles du jeu ; après une action, seulement son résultat. Un clic sur le cadre passe à la phrase suivante ; pendant l'écriture, il affiche la phrase en entier. Juste au-dessus : les objets à prendre.

Un personnage parle dès que le raider entre. La porte, les objets et l'inventaire sont disponibles quand il a fini.

Le bouton Inventaire ouvre un dialogue avec les objets du sac et, pour chacun, un bouton Utiliser.

Pour passer à la salle suivante, cliquer sur la porte dans l'image. Pour retourner dans la salle précédente, cliquer sur la flèche « Revenir » à gauche.

Quand une énigme garde la sortie, le cadre « Énigme » s'affiche : il faut y écrire la réponse. Quand le raider meurt, un dialogue l'annonce et propose de recommencer. Quand la partie est gagnée, le bouton Quitter devient Rejouer et relance une nouvelle partie. Quitter demande une confirmation, puis revient à l'écran d'accueil sans sauvegarder ; « Commencer le jeu » relance une nouvelle partie. Pour fermer le jeu, utiliser la croix de la fenêtre.

## Comment gagner

Exemple de partie sans perdre de vie :

1. Entrée : Prendre la torche, cliquer sur la porte.
2. Grand hall : Prendre la corde, répondre « Râ » à l'énigme.
3. Salle de la fosse : Inventaire > utiliser la corde, cliquer sur la porte.
4. Ermitage : écouter l'archéologue, Prendre l'épée et la clé rouillée, cliquer sur la porte.
5. Galerie sombre : Inventaire > utiliser la torche, lire l'inscription, cliquer sur la porte.
6. Salle du gardien : Inventaire > utiliser l'épée, répondre « homme » à l'énigme, Inventaire > utiliser la clé rouillée, cliquer sur la porte.

Le message « Vous avez trouvé le trésor. Vous avez gagné ! » s'affiche.

## Les salles

| Salle | On y trouve | Pour passer | Sans l'objet |
|---|---|---|---|
| Entrée | torche | libre | |
| Grand hall | corde, pièces d'or (inutiles) | énigme | |
| Salle de la fosse | rien | corde | une vie, on ne passe pas |
| Ermitage | clé rouillée, épée (archéologue) | libre | |
| Galerie sombre | un indice, visible avec la torche | torche | une vie, on ne passe pas |
| Salle du gardien | gardien momifié | épée, énigme et clé rouillée | une vie, on ne passe pas |
| Salle du trésor | le trésor | victoire | |

## Règles utiles

- Le sac contient 3 objets au plus. Un objet pris ne peut pas être reposé. Un objet utilisé au bon endroit quitte le sac ; ailleurs, il y reste.
- On peut revenir en arrière. Un obstacle franchi le reste : pas de défi à refaire, pas de vie perdue une deuxième fois.
- Exception : le plafond s'effondre à l'entrée de la galerie sombre. On ne peut plus revenir à l'ermitage : sans la torche, l'épée et la clé rouillée, la partie est perdue.
- Une mauvaise réponse, ou un passage tenté sans avoir utilisé le bon objet, retire une vie, et le raider reste dans la même salle. Avoir l'objet dans le sac ne suffit pas, et le jeu ne le rappelle pas. À zéro vie, la partie est perdue.

## Données

Les images sont dans `src/main/resources/images/` et la musique dans `src/main/resources/audio/`. Le jeu n'utilise pas de base de données. L'application à évaluer est le projet Maven, sous `src/main/java`.
