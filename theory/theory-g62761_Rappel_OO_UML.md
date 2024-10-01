Dev 3

Cours 1 : Rappel_oo

Question 1

1. Qu’affiche ce programme (en réfléchissant, sur papier, sans l’exécuter) ?

   A. La classe TestPoint va d'abord créer un point initialisé à x = 0 et y = 0 gâce au constructeur sans paramètres.
   B. La classe va afficher le point c'est à dire "(0, 0)".
   C. Grâce à la méthode move qui permet de déplacer un point en incrémentant les valuers de x et de y, on va ici déplacer le point en position 0+=2 pout x et 0+=2 pour y.
   D. La classe va afficher le point déplacé c'est à dire "(2, 2)"

2. Si vous changez la visibilité de la classe TestPoint en public, quelle erreur le compilateur rapporte-t-il ?

   Une erreur de classe, car la classe devrait être déclaré dans un fichier nommé TestPoint.java .

3. Si vous changez la visibilité de la classe Point en visibilité par défaut (retirer le modificateur public), obtenez-vous une erreur ? Si oui laquelle ?

   Aucune erreur

4. Remettez le code dans son état d’origine (la classe Point en public et la classe TestPoint en visibilité par défaut).

---

Question 2

1. Ajoutez dans la méthode principale de la classe TestPoint la ligne

   System.out.println(p.x);
   Quelle erreur obtient-on ? Remettez ensuite le code dans son état d’origine.

   On obtient une erreur qui nous dit que le point x est privé.

2. Ajoutez la méthode suivante à la classe Point

   public void move(int dx, int dy) {
   System.out.println("méthode move(int, int)");
   x += dx;
   y += dy;
   }
   Qu’affiche maintenant le programme ?

   Vu que les paramètres que nous avons entrés dans la méthode move sont des entiers, la méthode qui a été privilégié est celle que nous avons ajoutés maintenant c'est pourquoi nous avons le "méthode move(int, int)" qui s'est affiché.

3. Que se passe-t-il si on tente d’ajouter la méthode (le type de retour est différent mais le nombre et le type des paramètres sont identiques)

   public boolean move(double dx, double dy) {
   x += dx;
   y += dy;
   return true;
   }

   Une erreur nous dit que la méthode est déjà définies dans la classe.

4. Remettez le code dans son état d’origine.

---

Question 3

1. Modifiez le constructeur sans paramètre comme suit (ajout de l’appel println) :

   public Point() {
   System.out.println("test");
   this(0,0);
   }
   Quelle erreur obtient-on ?

   Une erreur nous dit que que le call doit être la première chose présente dans le constructeur, donc par exemple si on met le sout après le this(0,0) là ça marcherait.

2. Supprimez le constructeur sans paramètre de la classe Point.
   Quelle erreur de compilation obtient-on ?

   Une erreur dans le main car le point p que l'on crée est crée sans paramètres.

3. Supprimez l’autre constructeur. La classe Point ne définit plus aucun constructeur.

   Obtient-on toujours une erreur ? Pourquoi ?
   Non aucune
   Qu’affiche ce programme ?
   Le résultat attendu
   Lorsqu’une classe ne définit aucun constructeur, un constructeur par défaut sansparamètre est créé, c’est ce constructeur qui est utilisé à la première ligne :
   Point p = new Point();

4. Remettez le code dans son état d’origine.

---

Question 4

1. Qu’affiche ce programme ?

   Ce programme va créer un point intialisé à (0, 0), va ensuite créer un cercle de rayon 5 qui part du point crée juste au dessus ce qui va donc afficher le cercle suivant [(0,0), 5]
   On va ensuite déplacer ce cercle aux points x = 2 et y = 5 ce qui va afficher [(2,5), 5]
   Pour finir, on va mettre à l'échelle le cercle en multipliant par deux ce qui va donc donner [(2,5),10].

2. Combien d’instances différentes de la classe Point sont créées dans ce programme ?

   Un seul

---

Question 5

1. Qu’affiche ce programme ?

   Circle : [(0.0, 0.0), 5.0]
   Circle : [(2.0, 5.0), 5.0]
   Circle : [(0.0, 0.0), 5.0]

2. Combien d’instances de la classe Point et Circle sont créées dans ce programme ?

   Deux instances de Point et une instance Circle.

   Quelles sont les instances référencées par la variable p et p2 dans le main ?
   Elles font référence à l'instance de la classe Point.

   Quelle instance référence l’attribut center de l’instance c créée dans le main
   ?
   L'attribut center de l'instance c de Circle fait lui aussi référence à la même instance de Point, celle qui a été initialement créée et assignée à p.

3. Ajoutez une copie défensive à la ligne 14 de la classe Circle comme suit :

   this.center = new Point(center.getX(), center.getY()); //copie défensive.
   Qu’affiche maintenant le programme TestDefensiveCopy ?

   Circle : [(0.0, 0.0), 5.0]
   Circle : [(0.0, 0.0), 5.0]
   Circle : [(-2.0, -5.0), 5.0]

4. Remplacez la ligne 26 de la classe Circle par la ligne suivante :

   return new Point(center.getX(), center.getY()); //copie défensive
   Qu’affiche maintenant le programme TestDefensiveCopy ?

   Circle : [(0.0, 0.0), 5.0]
   Circle : [(0.0, 0.0), 5.0]
   Circle : [(0.0, 0.0), 5.0]

5. Après avoir effectué ces modifications au programme :

   Combien d’instances de la classe Point et Circle sont créées dans ce programme ?

   Une de Point et une de Circle

   Quelles sont les instances référencées par la variable p et p2 dans le main ?

   p est une instance de Point créée dans le main. Quand le cercle est initialisé avec new Circle(p, 5);, une copie de p est faite. Le cercle utilise donc cette copie, pas p.

   Quelle instance référence l’attribut center de l’instance c créée dans le main ?

   L'attribut center de c fait référence à cette copie de p, créée lors de la construction du cercle.

Question 6

1.  Qu’affiche le programme TestPoints ?

    (3.0, 6.0) - FF0000FF
    x: 3.0
    color : FF0000FF

2.  Quelle(s) erreur(s) de compilation obtient-on si on modifie la première ligne comme
    suit : Point p = new ColoredPoint(2, 4, 0xFF0000FF);

          Une erreur qui dit que la classe Point n'a pas accès à la méthode getColor.

    Quelle ligne pose problème et pourquoi ?

          Cette ligne de la classe ColoredPoint:
          System.out.println("color : " + String.format("%08X", p.getColor()));

    A-t-on toujours une erreur si on supprime (ou commente) cette ligne problématique ?
    Non

3.  Peut-on ajouter la ligne suivante au main ?
    ColoredPoint p2 = new Point(2, 4);

    Non cette ligne provoque une erreur de compilation.

4.  Peut-on remplacer le contenu de la méthode toString() de ColoredPoint via :return this.x +" - "+ this.y +" - "+ this.color;

    Non car les attributs sont privés

5.  Quelle erreur obtient-on si l’on modifie la déclaration de la classe Point comme
    suit, expliquez :
    public class Point extends ColoredPoint {
    ...
    }

          Cela causerait une erreur de compilation du type "circular inheritance". Cela créerait un cycle sans fin, car chaque classe essaie d'hériter de l'autre

6.  Quelle erreur obtient-on si on déclare final la classe Point :

    public final class Point {
    ...
    }

    Si la classe Point est déclarée comme final, il est impossible de créer une sous-classe qui en hérite.

7.  Remettez le code dans son état d’origine

Question 7

1. Peut-on ajouter la ligne suivante au main ?

   Object p3 = new Point(2, 4);

   Pourquoi ?

   Oui car toutes les classes hérite de la clasee object

2. Peut-on ajouter la ligne suivante au main ?

   Object p4 = new ColoredPoint(2, 4, 0xFF0000FF);

   Pourquoi ?

   Oui cela marche de la mm manière que pour la question d'au dessus

3. Peut-on ajouter la ligne suivante au main ?

   p.hashCode();

   Où est définie cette méthode ?
   Dans la classe object
   Pourquoi peut-on l’appeler sur un objet de type ColoredPoint ?
   Car toutes les classes héritent de cette méthode

4. Remettez le code dans son état d’origine

Question 8

1. Quelle erreur de compilation obtenez-vous si vous ajoutez

   System.out.println("test");

   comme première ligne du constructeur de la classe ColoredPoint ?
   (retirez cette ligne après avoir fait le test)
   Non on ne peut pas

2. Quelle erreur de compilation obtenez-vous si vous supprimez la ligne

   super(x,y);

   Une erreur de type: "cannot find symbol".

   dans le constructeur de la classe ColoredPoint ? A quoi sert cette ligne ?

   À utiliser le constructeur de sa classe parent

3. Après avoir supprimé la ligne au point précédent, ajoutez dans la classe Point le
   constructeur suivant :

   public Point() {
   this(0,0);
   }

   A-t-on toujours la même erreur qu’au point précédent ?

   Non cette fois le code compile car ceci permet d'initialiser les valeurs x et y par défaut.

4. Remettez le code dans son état d’origine.

Question 9:

1. Qu’affiche ce programme ?

   constructor of A
   constructor of B
   constructor of C

2. Supprimez le constructeur de la classe C, qu’affiche maintenant le programme ?

   constructor of A
   constructor of B

3. Après avoir remis le constructeur de la classe C, ajoutez dans chaque constructeur
   un appel explicite au constructeur de la super-classe (super();). Vérifiez que l’effet
   est bien identique.
   L'effet est bel et bien identique.

4. À votre avis, quelles sont les constructeurs de la classe Object ? Vérifiez en consultant la javadoc.

   La classe Object en Java a un constructeur par défaut c'est Object().

5. Remettez le code dans son état d’origine.

Question 10

1. Qu’affiche ce programme ?

   Point(0.0, 0.0) - not pinned
   Point(1.0, 1.0) - pinned

2. Selon vous, quelle méthode move est exécutée :
   ▷ celle de Point car la variable est déclarée de type Point ?
   ▷ celle de PinnablePoint car l’objet référencé par la variable à ce moment-là est de type PinnablePoint ?

   C'est la méthode move de PinnablePoint qui est exécutée, car l'objet référencé est de type PinnablePoint.

3. Ajoutez une exception à la méthode move.

   @Override
   public Point move(double dx, double dy) throws Exception {if(!pinned)
   super.move(dx, dy);
   else throw new Exception("Point is pinned, cannot move anymore");
   return this;
   }

   Quelle erreur obtenez-vous ?

   il y aura une erreur de compilation : "Unhandled exception type Exception".

4. Remplacez Exception par une IllegalStateException. Avez-vous toujours une
   erreur ? Pourquoi ?

   Non car on ne doit pas déclaré IllegalStateException dans la méthode.

5. Retirez la clause throws (mais gardez le throw), avez–vous une erreur ?

   une erreur de compilation "unreported exception IllegalStateException; must be caught or declared to be thrown".

6. Remplacez le type de retour par PinnablePoint, avez-vous une erreur ?'

   Non, il n'y aura pas d'erreur, car PinnablePoint est valide pour la méthode.

7. Remplacez le type de retour par Object, obtenez-vous une erreur ? pourquoi ?

   Non pcq object est un type valide car PinnablePoint hérite de Point qui hérite de Object.

8. Remplacez le modificateur d’accès public par protected, quelle erreur obtienton ?

   une erreur de compilation "move has protected access in Point".

9. Dans la méthode move, que fait l’appel "super.move(...);" ?

   L'appel super.move(...) appelle la méthode move de la classe parent Point et déplace le point si pinned est false

10. Remettez le code dans son état d’origine.

Question 11

1. Ajoutez le mot clé protected devant la méthode move. Que constatez-vous ?

   Que la méthode move est accessible uniquement pour les classes qui sont dans le mm package.

2. Remplacez protected par public. Que constatez-vous ?

   On peut maintenant y accéder dans toutes les classes

3. Modifiez la déclaration de la classe Point afin qu’elle implémente l’interface Movable :

   public class Point implements Movable {
   ...
   }

4. Remplacez Point par Movable dans les déclarations de TestPolymorphisme.

Qu’affiche le programme ?

Point(0.0, 0.0) - not pinned
Point(1.0, 1.0) - pinned
