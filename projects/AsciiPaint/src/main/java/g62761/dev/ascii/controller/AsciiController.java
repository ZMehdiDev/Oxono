package g62761.dev.ascii.controller;

import g62761.dev.ascii.model.*;
import g62761.dev.ascii.view.View;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
        AsciiPaint asciiPaint = new AsciiPaint(drawing);
        //Création de l'illustration

        while (!finish) {
            System.out.println("Que souhaitez vous faire: ");
            System.out.println("A) Ajouter une forme (Cercle, Rectangle ou Carré)");
            System.out.println("B) Afficher l'illustration");
            System.out.println("C) Afficher la liste des formes présentes dans l'illustration");
            System.out.println("D) Bouger une forme");
            System.out.println("E) Supprimer une forme");
            System.out.println("F) Changer la couleur d'une forme, ici c'est un  caractère");
            System.out.println("Finish pour quitter le programme");
            String choice = scan.nextLine();

            if (choice.startsWith("add")) {
                addShape(choice, asciiPaint);
            } else if (choice.equals("show")) {
                View view = new View();
                view.display(asciiPaint);
            } else if (choice.equals("list")) {
                for (Shape shape : drawing.getShapes()) {
                    System.out.println(shape);
                }
            } else if (choice.startsWith("move")) {
                moveShape(choice, asciiPaint);
            } else if (choice.startsWith("color")) {
                changeColor(choice, asciiPaint);
            } else if (choice.startsWith("delete")) {
                deleteShape(choice, asciiPaint);
            } else if (choice.startsWith("Finish")) {
                finish = true;
            } else if (choice.startsWith("group")) {
                groupShapes(asciiPaint);
                for (Shape shape : drawing.getShapes()) {
                    System.out.println(shape);
                }
            } else {
                System.out.println(" ");
                System.out.println("Commande non reconnue");
                Thread.sleep(1000); // Comme ça l'utilisateur comprend que
                                         // sa commande n'est pas bonne,
                                         // je trouve ça plus qualitatif
            }
        }
    }

    /*
    Ajoute une forme à l'illustration si la première commande est 'add'
     */
    private void addShape(String choice, AsciiPaint asciiPaint) {
        String regexAddCircle = "^add\\s+circle\\s+(\\d+)\\s+(\\d+)\\s+(\\d+)\\s+([a-zA-Z])$";
        String regexAddRectangle = "^add\\s+rectangle\\s+(\\d+)\\s+(\\d+)\\s+(\\d+)\\s+(\\d+)\\s+([a-zA-Z])$";
        String regexAddSquare = "^add\\s+square\\s+(\\d+)\\s+(\\d+)\\s+(\\d+)\\s+([a-zA-Z])$";

        Matcher matcherCircle = Pattern.compile(regexAddCircle).matcher(choice);
        Matcher matcherRectangle = Pattern.compile(regexAddRectangle).matcher(choice);
        Matcher matcherSquare = Pattern.compile(regexAddSquare).matcher(choice);
        if (matcherCircle.matches()) {
            int p1 = Integer.parseInt(matcherCircle.group(1));
            int p2 = Integer.parseInt(matcherCircle.group(2));
            int radius = Integer.parseInt(matcherCircle.group(3));
            char color = matcherCircle.group(4).charAt(0);
            asciiPaint.addCircle(p1, p2, radius, color);
        } else if (matcherRectangle.matches()) {
            int p1 = Integer.parseInt(matcherRectangle.group(1));
            int p2 = Integer.parseInt(matcherRectangle.group(2));
            int width = Integer.parseInt(matcherRectangle.group(3));
            int height = Integer.parseInt(matcherRectangle.group(4));
            char color = matcherRectangle.group(5).charAt(0);
            asciiPaint.addRectangle(p1, p2, height, width, color);
        } else if (matcherSquare.matches()) {
            int p1 = Integer.parseInt(matcherSquare.group(1));
            int p2 = Integer.parseInt(matcherSquare.group(2));
            int side = Integer.parseInt(matcherSquare.group(3));
            char color = matcherSquare.group(4).charAt(0);
            asciiPaint.addSquare(p1, p2, side, side, color);
        } else {
            System.out.println("Commande add non reconnue.");
        }
    }

    /*
    Bouge une forme si la première instruction est 'move'
     */
    private void moveShape(String choice, AsciiPaint asciiPaint) {
        String regexMove = "^move\\s+(\\d+)\\s+(\\d+)\\s+(\\d+)$";
        Matcher matcher = Pattern.compile(regexMove).matcher(choice);
        if (matcher.matches()) {
            int nbShape = Integer.parseInt(matcher.group(1));
            int p1 = Integer.parseInt(matcher.group(2));
            int p2 = Integer.parseInt(matcher.group(3));
            asciiPaint.moveShape(nbShape, p1, p2);
        } else {
            System.out.println("Commande move non reconnue.");
        }
    }

    private void groupShapes(AsciiPaint asciiPaint){
        asciiPaint.group();

    }

    /*
    Change la couleur d'une forme choisi par l'utilisateur
     si la première commande est 'color'
     */
    private void changeColor(String choice, AsciiPaint asciiPaint) {
        String regexColor = "^color\\s+(\\d+)\\s+([a-zA-Z])$";
        Matcher matcher = Pattern.compile(regexColor).matcher(choice);
        if (matcher.matches()) {
            int nbShape = Integer.parseInt(matcher.group(1));
            char color = matcher.group(2).charAt(0);
            asciiPaint.setColor(nbShape, color);
        } else {
            System.out.println("Commande color non reconnue.");
        }
    }

    /*
    Supprime une forme choisi par l'utilisateur
    si la première instruction est 'delete'
     */
    private void deleteShape(String choice, AsciiPaint asciiPaint) {
        String regexDelete = "^delete\\s+(\\d+)$";
        Matcher matcher = Pattern.compile(regexDelete).matcher(choice);
        if (matcher.matches()) {
            int nbShape = Integer.parseInt(matcher.group(1));
            asciiPaint.removeShape(nbShape);
        } else {
            System.out.println("Commande delete non reconnue.");
        }
    }
}
