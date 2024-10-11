Question 1

1.  Dans la classe HelloWorld modifiez le code d’instanciation de la scène ci-dessous
    en modifiant la valeur des paramètres numériques.

        Scene scene = new Scene(root, 250, 100);
        Quel est l’effet de ce changement de paramètres ?

        Le changement est que si par exemple, nous doublons les valeurs de x et de y, la taille de
        de la fenêtre de l'éxécutbale qui s'ouvrira sera doublé.

2.  Juste après avoir modifié le titre de la primaryStage ajoutez le code ci-dessous :

    primaryStage.initStyle(StageStyle.TRANSPARENT);

    Quel est l’effet de cette méthode initStyle() sur la fenêtre ? Après consultation
    de la javadoc 5 de la classe Stage donnez les valeurs possibles de l’énumération
    StageStyle.

    L'effet est que le primaryStage deviendra invisible et voici les valeurs suivantes sera:
    Une scène possède l'un des styles suivants :

    StageStyle.DECORATED- une scène avec un fond blanc uni et des décorations de plate-forme.
    StageStyle.UNDECORATED- une scène avec un fond blanc uni et sans décoration.
    StageStyle.TRANSPARENT- une scène avec un fond transparent et sans décorations.
    StageStyle.UTILITY- une scène avec un fond blanc uni et des décorations de plate-forme minimales.

3.  Afin de placer le composant Text au centre de l’écran, la méthode setCenter()
    de la classe BorderPane est appelée

        BorderPane root = new BorderPane();
        root.setCenter(helloText);

        Que ce passe-t-il si on choisit d’appeler une des méthodes ci-dessous ?

        ▷ setTop(): ça le mettra en haut à gauche
        ▷ setBottom(): ça le mettra en bas à gauche
        ▷ setLeft(): ça le mettra en haut à gauche
        ▷ setRight(): ça le mettra en haut à droite

Exercice
En vous aidant de la documentation modifiez la classe HelloWorldProperty pour que
le texte soit souligné.

    helloText.setUnderline(true);

1.  Quel est la différence de comportement entre les trois CheckBox de la classe
    HelloWorldCheckBox ?

        La première permet de choisir entre un V ou rien,
        la deuxième entre un V ou rien mais elle est initialisé avec une barre verticale
        et la troisième peut être entre rien, un V ou une barre.

2.  Quel est l’effet sur l’affichage des CheckBox si on supprime les lignes de code cidessous ?

    BorderPane.setAlignment(checkBox1, Pos.CENTER);
    BorderPane.setAlignment(checkBox3, Pos.CENTER);

    checkBox1 et checkBox3 perdront leur alignement centré et seront déplacés en haut de leur zone respective

Question 3

1.  Modifiez la classe HelloWorldtextField et transformez le composant TextField
    en un PasswordField. Quelles sont les conséquences de cette modification ?

        Les lettres qu'on rentre sont remplacé par des petits points pour plu de sécurité

2.  Lors de l’exécution de HelloWorldTextFieldAction, que se passe-t-il après avoir
    pressé la touche enter ?

        On me dit que mon username est sauvegardé et que je ne peux pas le changer

Question 4

1.  Dans le code de présentation ci-dessous, nous avons ajouté l’utilisation du composant
    Button qui possède également la propriété onAction. Essayez de comprendre ce qui se
    produit lors d’une pression sur le bouton de cet écran et expliquez-le brièvement.

        Un texte area avec certaine dimension est crée, et un bouton est implémenté aussi.
        Ensuite lorsque ce bouton est pressé, il affiche en console le texte que l'utilisateur a
        écrit dnas la textArea.

Question 5:

Vérifiez via la documentation ce que retourne la méthode getChildren(). Quel peut
être l’intérêt d’un tel type de retour ?

    Le type de retour est une liste d'objets de type Node, où chaque Node est un élément de l'interface utilisateur (comme des boutons, des étiquettes, etc.).Vérifiez via la documentation ce que retourne la méthode getChildren(). Quel peut
    être l’intérêt d’un tel type de retour ?

1.  Le layout VBox 17 place les composants sur une ligne verticale de haut en bas
    les uns en dessous des autres. Transformez la classe HBoxSample en une classe
    VBoxSample afin de disposer d’un écran comme sur la figure 14 page précédente ;

        Il faut juste changer le type de l'instance root en une instance VBox

2.  Pour ajouter les composants au layout vous avez utilisé la méthode addChildren().
    Pouvez-vous modifier votre code en utilisant la méthode addAll() ?

    Oui, on peut il faut l'écrire de cette manière:
    root.getChildren().addAll(checkBox1, checkBox2,
    checkBox3);

3.  Dans la documentation du Layout VBox vous trouverez la remarque suivante :
    VBox does not clip its content by default, so it is possible that childrens’ bounds
    may extend outside its own bounds if a child’s min size prevents it from being fit
    within the vbox.. Quel impact sur le développement de nos interfaces graphiques
    peut avoir cette notion de clip ? Quelles méthodes sont à notre disposition pour
    gérer cette notion ?

    Cela signifie que si un élément enfant (ou plusieurs) a une taille minimale supérieure à l'espace disponible dans le VBox, cet élément pourrait déborder de la zone visible du VBox. Autrement dit, les enfants peuvent s'étendre en dehors des limites de leur parent (VBox),
    ce qui peut entraîner des problèmes d'affichage,
    comme des chevauchements ou des éléments cachés.

Question 7

1.  Au sein d’un GridPane placez plusieurs composants dans une même cellule.
    Comment sont-ils répartis au sein de cette cellule ?

        Ils peuvent se supperposé si on ne les organise pas correctement.

2.  Remplacez les paramètres de la méthode statique GridPane.setHalignment(
    lblPassword, HPos.RIGHT) par GridPane.setHalignment(lblPassword, HPos.CENTER).
    Quel est l’impact sur l’affichage de l’écran ?

        Aucun

3.  Remplacez les paramètres de la méthode statique GridPane.setFillWidth(
    tfdPassword, false) par GridPane.setFillWidth(tfdPassword, true).
    Quel(s) changements(s) pouvez-vous noter ?

    Ça allonge la ligne d'entrée du password
