package g62761.dev.ascii.controller;

import g62761.dev.ascii.model.*;
import g62761.dev.ascii.model.command.Command;
import g62761.dev.ascii.model.command.CommandManager;
import g62761.dev.ascii.view.View;

import java.util.*;


public class AsciiController {

    private boolean finish = false;
    Scanner scan = new Scanner(System.in);

    public void start() throws InterruptedException {
        System.out.println("Veuillez entrer la largeur de l'illustration: ");
        int width = scan.nextInt();
        scan.nextLine();
        System.out.println("Maintenant entré la longueur: ");
        int height = scan.nextInt();
        scan.nextLine();
        Drawing drawing = new Drawing(width, height);
        Stack<Command> undoStack = new Stack<>();
        Stack<Command> redoStack = new Stack<>();

        CommandManager commandManager = new CommandManager(undoStack, redoStack);
        AsciiPaint asciiPaint = new AsciiPaint(drawing, commandManager);
        //Création de l'illustration

        while (!finish) {
            System.out.println("Que souhaitez vous faire: ");
            System.out.println("A) Ajouter une forme (Cercle, Rectangle ou Carré)");
            System.out.println("B) Afficher l'illustration");
            System.out.println("C) Afficher la liste des formes présentes dans l'illustration");
            System.out.println("D) Bouger une forme");
            System.out.println("E) Supprimer une forme");
            System.out.println("F) Changer la couleur d'une forme, ici c'est un  caractère");
            System.out.println("G) Grouper des formes");
            System.out.println("H) Dégrouper un groupe");
            System.out.println("I) Défaire la commande qui veint d'être faite");
            System.out.println("J) Répéter votre précédente commande");
            System.out.println("Finish pour quitter le programme");
            String choice = scan.nextLine();

            if (choice.startsWith("add")) {
                asciiPaint.addShape(choice, asciiPaint);
            } else if (choice.equals("show")) {
                View view = new View();
                view.display(asciiPaint);
            } else if (choice.equals("list")) {
                for (Shape shape : drawing.getShapes()) {
                    System.out.println(shape);
                }
            } else if (choice.startsWith("move")) {
                asciiPaint.moveShape(choice, asciiPaint);
            } else if (choice.startsWith("color")) {
                asciiPaint.changeColor(choice, asciiPaint);
            } else if (choice.startsWith("delete")) {
                asciiPaint.deleteShape(choice, asciiPaint);
            } else if (choice.startsWith("Finish")) {
                finish = true;
            } else if (choice.startsWith("group")) {
               asciiPaint.groupForm();
            } else if (choice.startsWith("ungroup")) {
                System.out.println("Entrez le numéro du groupe a dégrouper");
                int index = scan.nextInt();
                asciiPaint.ungroup(index);
            } else if (choice.startsWith("undo")) {
                asciiPaint.undo();
            } else if (choice.startsWith("redo")) {
                asciiPaint.redo();
            } else {
                System.out.println(" ");
                System.out.println("Commande non reconnue");
                Thread.sleep(1000); // Comme ça l'utilisateur comprend que
                                         // sa commande n'est pas bonne,
                                         // je trouve ça plus qualitatif
            }
        }
    }
}
