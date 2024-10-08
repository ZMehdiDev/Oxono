Question 1:

1.  Donner une expression lambda permettant de filter les personnes dont le nom commence par la lettre J

    List<Person> filteredList3 = filter(myList, p -> p.getFirstname().charAt(0) == 'J');

2.  Donner une expression lambda permettant de filter les personnes dont le nom commence par la lettre J et dont l’âge est inférieur à 50.

    List<Person> filteredList3 = filter(myList, p -> p.getFirstname().charAt(0) == 'J' && p.getAge()<50);

Question 2:

▷ Simplifiez le code grâce à l’utilisation d’une expression lambda pour définir le comparateur.

    Collections.sort(list, (word, word2) ->
                word.length() - word2.length());

▷ Donnez une expression lambda pour trier la liste en fonction de l’ordre alphabétique de la première lettre.

     Collections.sort(list, (word, word2) ->
                (int)word2.charAt(0) - (int)word.charAt(0));

Question 3:

1. NON
2. NON
3. ACCEPTÉ
4. NON
5. NON
6. ACCEPTÉ
7. NON
8. NON
