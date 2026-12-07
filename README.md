# War (La Bataille)

Jeu de cartes **La Bataille** en Java (Swing), avec cartes animées et graphismes pixel art. Vous jouez contre un adversaire automatique.

**Cours :** Programmation orientée objet – Java (INFO – S5), Pr. Nouhaila Idrissi
**Université :** Université Chouaib Doukkali, Faculté des Sciences, 2026/2027
**Auteur :** Soufiane Boudinar

▶️ **Vidéo de présentation :** https://www.youtube.com/watch?v=J5vT33Vo04s

---

## Règles du jeu

- Le paquet contient 54 cartes (52 cartes + 2 jokers). Il est mélangé, puis chaque joueur reçoit 27 cartes.
- Ordre des cartes : du 2 (le plus faible) à l'as, puis les jokers (les plus forts).
- À chaque tour, chaque joueur joue la carte du dessus de sa main. La plus forte gagne et le gagnant met les deux cartes dans sa défausse.
- Quand la main d'un joueur est vide, sa défausse devient sa nouvelle main.
- En cas d'égalité, c'est la **bataille** : chaque joueur pose 3 cartes face cachée, puis 1 carte face visible. La plus forte carte visible remporte toutes les cartes de la table. Nouvelle égalité = nouvelle bataille.
- Un joueur qui n'a plus aucune carte (main et défausse vides) perd la partie.

## Comment jouer

1. Lancer le programme et attendre l'animation d'introduction.
2. Cliquer sur **Play card** : les deux joueurs jouent une carte, puis les cartes vont vers la défausse du gagnant.
3. Pendant une bataille, cliquer une fois par paire de cartes (3 paires cachées, puis la paire décisive).

Le bouton est grisé pendant les animations. À la fin de la partie, il affiche le gagnant.

Le joueur 2 (automatique) est en haut, le joueur 1 en bas. Chaque joueur a sa main (pile face cachée) et, à droite, sa défausse.

## Installation

**Prérequis :** JDK 25 et aucune bibliothèque externe.

**Avec IntelliJ IDEA :** ouvrir le dossier du projet, marquer `src` comme *Sources root*, puis lancer la classe `Main`.

**En ligne de commande** (depuis la racine du projet) :

```bash
mkdir -p out/production/War
javac -d out/production/War $(find src -name "*.java")
cp -r src/assets out/production/War/
java -cp out/production/War Main
```

Le dossier `assets` doit être copié à côté des classes compilées, car les images sont chargées depuis le classpath.

## Structure du projet

```
src/
├── Main.java            Lance le jeu
├── Game.java            Fenêtre et bouton (classe interne DealListener)
├── GamePanel.java       Affichage et animations
├── Logic.java           Règles : tours, batailles, gagnant
├── RoundListener.java   Interface : informe la fenêtre de la fin d'un tour
├── TestErreurs.java     Test du cas « joueur sans cartes »
├── cards/               Card, Number, Court, Ace, Joker
├── game/                Deck, Hand, DiscardPile, Table, Player, EmptyHandException
└── assets/              Images des cartes, de la table et des animations
```

## Notions de POO utilisées

- **Héritage :** `Card` est la classe mère de `Number`, `Court`, `Ace` et `Joker`.
- **Interface :** `RoundListener`, implémentée par `Game`.
- **Classe interne :** `DealListener` dans `Game` (clic sur le bouton).
- **Exception personnalisée :** `EmptyHandException`, levée par `Player` quand il n'a plus de cartes, et gérée dans `GamePanel`.
- **Collections génériques :** `Stack<Card>`, `ArrayList<Image>`, `HashMap<String, Image>`.

## Tests et documentation

- **Test :** lancer `TestErreurs`. Il doit afficher `OK: Player 1 has no cards left to play`.
- **Javadoc :** dans `docs/javadoc` (ouvrir `index.html` dans un navigateur).

## Non inclus

Sauvegarde de données (CRUD, base de données, JDBC) et expressions lambda.

## Crédits

Graphismes pixel art : [Cute Pixel Playing Cards](https://magory.itch.io/cute-pixel-playing-cards) par Magory (itch.io).
