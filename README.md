# JDict : un dictionnaire hors ligne en Java

Projet de la SAE du semestre 3 (BUT Informatique, Université Gustave Eiffel), module L1 bis.

JDict prend le Wiktionary (en français ou en anglais) et en fait un dictionnaire qu'on peut utiliser
sans Internet. Après, on peut chercher la définition d'un mot très vite. Il sert aussi pour le moteur
de jeu en C (module L1) : il lui donne la liste des mots autorisés et la fréquence des lettres.

- Auteur : Mohamed Fettoul, BUT2 Info, TDA, TP Alpha (alternant)
- Licence : MIT, voir `LICENSE`
- Le rapport (comment ça marche, mes choix, les tests) est dans `doc.pdf`


## Compiler

Il faut Java 25 (ou plus récent) et Maven.

```bash
mvn package
export CLASSPATH=$PWD/target/jdict.jar
```

`mvn package` compile le projet, lance les tests et crée `target/jdict.jar`. Ce jar contient aussi
les bibliothèques, donc il marche tout seul. La ligne `export` sert à pouvoir lancer les commandes
d'en dessous sans dire à chaque fois où est le jar.

Pour lancer juste les tests : `mvn test`.


## Utiliser

1. Télécharger le dump du Wiktionary sur https://dumps.wikimedia.org/
   (`frwiktionary-latest-pages-articles.xml.bz2` pour le français, `enwiktionary-...` pour l'anglais).

2. Créer le dictionnaire (ça prend un moment, le dump est très gros) :

```bash
cat frwiktionary-latest-pages-articles.xml.bz2 | java fr.univ_eiffel.DictionaryMaker fr definitions
```

Ça crée `definitions.dict` et `definitions.index`. Pour l'anglais, on met `en` à la place de `fr`.

3. Les autres commandes :

| Ce qu'on veut faire | Commande |
| --- | --- |
| Chercher un mot | `java fr.univ_eiffel.jdict.DictionarySearcher definitions congres` |
| Chercher toutes les façons d'écrire un mot (on l'écrit en majuscules) | `java fr.univ_eiffel.jdict.DictionarySearcher definitions CONGRES` |
| Avoir le résultat en YAML | `java fr.univ_eiffel.jdict.DictionarySearcher definitions yaml:CONGRES` |
| Sortir la liste des mots (en majuscules, sans accents) | `java fr.univ_eiffel.jdict.NormalizedExtractor definitions > words.txt` |
| Garder seulement certains types de mots | `java fr.univ_eiffel.jdict.NormalizedExtractor definitions "nom propre,adjectif" > words.txt` |
| Calculer la fréquence des lettres | `java fr.univ_eiffel.jdict.CharTableMaker definitions > chartable.txt` |
| Mode interactif (on tape les mots un par un) | `java fr.univ_eiffel.jdict.InteractiveUI definitions` |

À savoir :
- `definitions`, c'est le nom du dictionnaire : JDict va chercher `definitions.dict` et `definitions.index`.
- Si le mot n'existe pas, `DictionarySearcher` affiche « Aucun résultat » et s'arrête avec le code 1.
- Dans le mode interactif : `aide` pour l'aide, `info` pour les infos du dictionnaire, `quitter` (ou Ctrl+D) pour sortir.
- Pour le moteur de jeu en C : `words.txt` sert à `dictionnary_build` et `chartable.txt` sert à `grid_build`.
- Pour utiliser JDict comme serveur avec javanetworkize (c'est l'outil donné par le prof, il n'est pas dans le rendu :
  il faut le mettre dans un dossier `javanetworkize/` et faire `mvn package` dedans) :
  `java -jar javanetworkize/target/javanetworkize.jar -port 7070 -- java fr.univ_eiffel.jdict.DictionarySearcher definitions`

Les dictionnaires créés font plusieurs centaines de Mo, donc ils ne sont pas dans le rendu : il faut les refaire.
