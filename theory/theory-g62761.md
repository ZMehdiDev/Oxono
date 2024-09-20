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

2. Combien d’instances de la classe Point et Circle sont créées dans ce programme ?
   Quelles sont les instances référencées par la variable p et p2 dans le main ?
   Quelle instance référence l’attribut center de l’instance c créée dans le main
   ?
3. Ajoutez une copie défensive à la ligne 14 de la classe Circle comme suit :

   this.center = new Point(center.getX(), center.getY()); //copie défensive.
   Qu’affiche maintenant le programme TestDefensiveCopy ?

4. Remplacez la ligne 26 de la classe Circle par la ligne suivante :

   return new Point(center.getX(), center.getY()); //copie défensive
   Qu’affiche maintenant le programme TestDefensiveCopy ?

5. Après avoir effectué ces modifications au programme :

   Combien d’instances de la classe Point et Circle sont créées dans ce programme ?
   Quelles sont les instances référencées par la variable p et p2 dans le main ?
   Quelle instance référence l’attribut center de l’instance c créée dans le main ?
