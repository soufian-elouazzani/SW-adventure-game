Raider of the Lost Pyramid
==========================

Auteurs
-------
ELOUAZZANI Soufian
BOUTI Chaimae

Jeu d'exploration en Java (Swing). Le raider entre dans la pyramide,
se déplace de salle en salle, ramasse des objets, parle aux personnages
et doit atteindre le trésor.

Prérequis
---------
- JDK 17 ou plus récent. La commande javac doit être dans le PATH
  (un JRE seul ne suffit pas).
- Apache Maven 3.8 ou plus récent.

Vérification :
  javac -version
  mvn -version

Lancer le jeu
-------------
Depuis le répertoire qui contient pom.xml :

  mvn -q compile exec:java

La fenêtre « Raider of the Lost Pyramid » s'ouvre. Aucun mot de passe
ni fichier de configuration n'est demandé.

Tests des règles (sans ouvrir la fenêtre) :

  mvn -q test

La fenêtre
-----------
En haut : le titre, le nom de la salle, les vies, puis l'image.
Au milieu : la description, les personnages, ce qui est au sol,
et la liste « Vous pouvez ».
Sous le texte : le message de la dernière action, puis le sac (places / 5).
En bas : les boutons, qui reprennent les actions du texte.

Quand une énigme est en cours, les réponses s'affichent dans le cadre
« Énigme ». Quand la partie est gagnée ou perdue, il ne reste que
le bouton Quitter. Quitter ferme la fenêtre sans sauvegarder.

Comment gagner
--------------
Le raider commence à l'entrée, sac vide, trois vies.

  1. Prendre torche, Aller nord.
  2. Prendre clé rouillée, Aller ouest.
  3. Prendre corde, Parler (l'archéologue donne l'épée et un indice),
     Aller est.
  4. Utiliser corde, Aller est (couloir).
  5. Utiliser épée, puis au choix :
     - Utiliser clé rouillée, Aller est
     - ou Aller est, puis répondre « Le soleil »

Le message « Vous avez trouvé le trésor. Vous avez gagné. » s'affiche.

Règles utiles
-------------
- Le sac contient 5 objets au plus. Utiliser les pièces d'or les
  repose au sol et libère une place.
- Sans torche, le couloir reste obscur : avancer vers le gardien
  ne retire pas de vie.
- Sans épée, le gardien frappe et retire une vie. À zéro vie,
  la partie est perdue.
- Une mauvaise réponse à l'énigme retire une vie. L'amulette absorbe
  le premier échec, puis se brise. Une énigme réussie n'est plus rejouée.
- La porte du trésor s'ouvre avec la clé rouillée ou avec la bonne
  réponse. Elle ne se referme pas. Le trésor s'affiche mais ne peut
  pas être emporté.
- Observer, dans une salle éclairée, peut révéler une inscription.

Carte
-----
  Entrée --nord--> Grand hall --est (corde)--> Couloir --est--> Trésor
                       |
                     ouest
                       |
                    Ermitage

Données
-------
Les images des salles sont dans src/main/resources/images/.
Le jeu n'utilise pas de base de données.
L'application à évaluer est le projet Maven, sous src/main/java.
