Question 1

1. Quelle erreur lève le compilateur si vous tentez d’ajouter la ligne ci-dessus ?

   'Double(double)' is deprecated since version 9 and marked for removal'
   En gros on ne peut mettre un double dans la méthode setElement.

2. Lors de l’instanciation et de l’assignation à la ligne
   Box<Integer> box = new Box<Integer>(new Integer(42)); quel avertissement donne
   le compilateur ?

   Le compilateur nous dit que le constructeur Integer est obsolète depuis la version 9.

Question 2

1.  À votre avis, le type Box<Integer> est-il un sous-type du type Box<Object> ? En d’autres
    mots, peut-on écrire
    Box<Object> box = new Box<Integer>(42);

        Non, Box<Integer> n'est pas une sous classe de de Box<Object> car À votre avis, le type Box<Integer> est-il un sous-type du type Box<Object> ? En d’autres
        mots, peut-on écrire
        Box<Object> box = new Box<Integer>(42);
        nous renvoie une erreur.

Question 3

1.  Quelle erreur lève le compilateur à la ligne 6 ?

    La même erreur que en haut, le constructeur de Integer est obsolète depuis la version 9.

2.  Remplacez la ligne 6 par
    Box<Integer> box = new Box<Integer>(new Integer(42));
    quelle erreur lève maintenant le compilateur et à quelle ligne ?

        L'erreur est maintenant à la ligne 11, on nous que type requis est Integer,
        donc si on remplace Douuble par Integer, ça marche mais tjrs avec a petite erreur du compilateur pr le consrtucteur de Integer.

Question 4

▷ Quelle erreur lève le compilateur et à quelle ligne ?

    À la ligne 12, le type utilisé n'est pas bon, on demande un "capture of ?"

Question 5

1. Quelle erreur signale le compilateur si l’on retire extends Comparable<T> dans l’entête de la classe comme suit ? public class Pair<T>...

   La méthode compareTo n'est plus disponible.

Question 6

▷ Quelle erreur lève le compilateur si l’on remplace la 1er ligne du main par la ligne
suivante ? Pourquoi ?
Pair<Number> pair = new Pair<>(new Integer(32), new Integer(42));

    Number is not within bounds of type-variable T,
    Celà signifieque la valeur que l'on veut assigner générique que l'on veut associer à T ne respecte pas les bonnes conditions.

Question 7

1.  Voici un en-tête de méthode générique de la classe Collections :
    static <T> void copy(List<? super T> d, List<? extends T> s)
    Cette méthode est plus générale que la méthode :
    static <T> void copy2(List<T> d, List<T> s)
    Pour montrer cela, donnez un exemple d’appel de la méthode copy tel que le type
    de d est différent du type de s.

    psvm{
    List<Number> final = new ArrayList<>(Array.asList(0,0,0));

         List<Integer> origine = new ArrayList<>(Array.asList(0,1,2));

         Collections.copy(origine, final);

         sout(final) --> ça affichera 0,1,2

    }

2.  Voici un en-tête de méthode générique de la classe Collections :
    static <T> void sort(List<T> list, Comparator<? super T> c)
    Donnez un exemple d’appel de cette méthode en spécifiant le type de chaque
    argument.

    psvm{

        List<String> list = new ArrayList<>();
        list.add("Banane");
        list.add("Poteau");
        list.add("Ordi");

         Comparator<String> comparator = (s1, s2) -> s2.compareTo(s1);

         Collections.sort(list, comparator)

         sout(list) --> Ça affichera Banane, Ordi, Poteau

    }
