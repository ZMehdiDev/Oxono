Question 1

1. un matricule de l’ESI, par exemple g12345 est un matricule valide ;

   "^g\d{5}$"

2. une liste de matricule de l’ESI, chacun étant séparé du suivant par un espace ;

   "^(g\d{5}(\s+g\d{5})\*)$"

3. une texte qui commence par « Bonjour » et termine par « merci. » : « Bonjour, nous
   avons bien reçu votre message, merci. » est un texte qui match ;

   ^Bonjour.\*merci\.%

4. les commande de type add circle 12 10 5 r, à savoir la chaîne de caractère add
   suivie d’un (ou plusieurs espaces), suivi de circle suivi de trois nombres naturels
   puis un unique caractère ;

   ^add\s+circle\s+\d+\s+\d+\s+\d+\s+[a-zA-Z]$

5. les commandes de type move 11 -5 3 (qui permet de bouger la forme numéro 12
   de -5 sur l’axe des x et de 3 sur l’axe des y). Les deux derniers nombres peuvent
   donc être négatifs (pas le premier).

   ^move\s+\d+\s+-?\d+\s+-?\d+$

Question 2

1.Que contient le group zéro ? Décommentez le code pour le savoir.

    La date complète: 16-09-2024
