package g62761.dev.ascii.model;

import g62761.dev.ascii.model.command.AddCommand;
import g62761.dev.ascii.model.command.Command;
import g62761.dev.ascii.model.command.CommandManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AsciiPaint {

    private final Scanner scan = new Scanner(System.in);
    private final Drawing drawing; // Instance de Drawing pour contenir les formes

    private final CommandManager commandManager;

    public AsciiPaint(Drawing drawing, CommandManager commandManager) {
        this.drawing = drawing;
        this.commandManager = commandManager;
    }

    public void addShape(String choice, AsciiPaint asciiPaint) {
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
            Circle circle = new Circle(new Point(p1, p2), radius, color);
            Command command = new AddCommand(asciiPaint.getDrawing(), circle);
            asciiPaint.getCommandManager().Do(command);
        } else if (matcherRectangle.matches()) {
            int p1 = Integer.parseInt(matcherRectangle.group(1));
            int p2 = Integer.parseInt(matcherRectangle.group(2));
            int width = Integer.parseInt(matcherRectangle.group(3));
            int height = Integer.parseInt(matcherRectangle.group(4));
            char color = matcherRectangle.group(5).charAt(0);
            Rectangle rectangle = new Rectangle(new Point(p1, p2), width, height, color);
            Command command = new AddCommand(asciiPaint.getDrawing(), rectangle);
            asciiPaint.getCommandManager().Do(command);
        } else if (matcherSquare.matches()) {
            int p1 = Integer.parseInt(matcherSquare.group(1));
            int p2 = Integer.parseInt(matcherSquare.group(2));
            int side = Integer.parseInt(matcherSquare.group(3));
            char color = matcherSquare.group(4).charAt(0);
            Square square = new Square(new Point(p1, p2), side, side, color);
            Command command = new AddCommand(asciiPaint.getDrawing(), square);
            asciiPaint.getCommandManager().Do(command);
        } else {
            System.out.println("Commande add non reconnue.");
        }
    }



    /*
    Bouge une forme si la première instruction est 'move'
     */
    public void moveShape(String choice, AsciiPaint asciiPaint) {
        // Regex pour plusieurs IDs
        String regexMove = "^move\\s+(\\d+(?:\\s+\\d+)*?)\\s+(\\d+)\\s+(\\d+)$";
        Matcher matcher = Pattern.compile(regexMove).matcher(choice);
        if (matcher.matches()) {
            // Récupération des IDs de formes
            String[] shapeIdsStr = matcher.group(1).split("\\s+");
            int deltaX = Integer.parseInt(matcher.group(2));
            int deltaY = Integer.parseInt(matcher.group(3));

            // Conversion des IDs en tableau d'entiers
            int[] shapeIds = Arrays.stream(shapeIdsStr)
                    .mapToInt(Integer::parseInt)
                    .toArray();

            // Déplacement des formes
            asciiPaint.moveShape(shapeIds, deltaX, deltaY);
        } else {
            System.out.println("Commande move non reconnue.");
        }
    }


    /*
    Change la couleur d'une forme choisi par l'utilisateur
     si la première commande est 'color'
     */
    public void changeColor(String choice, AsciiPaint asciiPaint) {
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
    public void deleteShape(String choice, AsciiPaint asciiPaint) {
        String regexDelete = "^delete\\s+(\\d+)$";
        Matcher matcher = Pattern.compile(regexDelete).matcher(choice);
        if (matcher.matches()) {
            int nbShape = Integer.parseInt(matcher.group(1));
            asciiPaint.removeShape(nbShape);
        } else {
            System.out.println("Commande delete non reconnue.");
        }
    }



    public char getColorAt(int x, int y) {
        for (Shape s : drawing.getShapes()) {
            if (s.isInside(new Point(x, y))) {
                return s.getColor();
            }
        }
        return ' ';
    }

    public int getWidth() {
        return drawing.getWidth();
    }

    public int getHeight() {
        return drawing.getHeight();
    }

    public void setColor(int index, char color) {
        drawing.getShapes().get(index).setColor(color);
    }

    public void moveShape(int[] shapeIds, double deltaX, double deltaY) {
        for (int id : shapeIds) {
            Shape shape = drawing.getShapes().get(id); // Récupérer la forme par son ID
            if (shape != null) {
                shape.move(deltaX, deltaY); // Déplacer chaque forme
            } else {
                System.out.println("Shape with ID " + id + " not found.");
            }
        }
    }

    public void removeShape(int index) {
        drawing.getShapes().remove(index);
    }

    public void groupForm() {
        List<Integer> idsToGroup = new ArrayList<>();
        boolean grouping = true;

        while (grouping) {
            System.out.println("Entrez l'identifiant de la forme à grouper (ou 'ok' pour terminer) :");
            String input = scan.nextLine(); // Utiliser nextLine pour lire la saisie

            if (input.equalsIgnoreCase("ok")) { // Vérifier si l'utilisateur a entré 'ok'
                grouping = false; // Arrêter la boucle
            } else {
                try {
                    int shapeId = Integer.parseInt(input); // Essayer de convertir l'entrée en entier
                    idsToGroup.add(shapeId); // Ajouter l'identifiant à la liste
                } catch (NumberFormatException e) {
                    System.out.println("Entrée non valide. Veuillez entrer un nombre entier ou 'ok' pour terminer.");
                }
            }
        }
        int[] tab = idsToGroup.stream().mapToInt(i -> i).toArray();
        group(tab);

        // Afficher les numéros des formes groupés
        System.out.println("Formes groupées : " + Arrays.toString(tab));

    }
    public void group(int... index) {
        System.out.println("Taille du tableau index : " + index.length);

        if (index.length == 0) {
            System.out.println("Erreur : aucun indice de forme fourni pour le regroupement.");
            return;
        }

        for (int i : index) {
            if (i < 0 || i >= drawing.getShapes().size()) {
                System.out.println("Erreur : indice " + i + " hors des limites des formes disponibles.");
                return;
            }
        }

        // 1. Déterminer la couleur du groupe en utilisant la couleur de la dernière forme
        char color = drawing.getShapes().get(index[index.length - 1]).getColor();

        // 2. Créer un groupe avec la couleur déterminée
        Group group = new Group(color, new ArrayList<>());

        // 3. Ajouter les formes spécifiées par `index` au groupe
        for (int i : index) {
            Shape shape = drawing.getShapes().get(i);
            group.addShape(shape);
        }

        // 4. Supprimer les formes individuelles du dessin
        List<Shape> shapesToRemove = new ArrayList<>();
        for (int i : index) {
            shapesToRemove.add(drawing.getShapes().get(i));
        }
        drawing.getShapes().removeAll(shapesToRemove);

        // 5. Ajouter le groupe au dessin
        drawing.getShapes().add(group);
    }

    public void ungroup(int index) {
        if (isGroup(index)) {
            List<Shape> shapeList = getShapesInGroup(index);
            System.out.println(shapeList);
            System.out.println("Nombre de formes dans le groupe : " + shapeList.size());

            // Ajoute toutes les formes au dessin avant de supprimer le groupe
            for (Shape s : shapeList) {
                System.out.println(s);
                drawing.getShapes().add(s);
            }

            // Supprime le groupe une fois que toutes les formes ont été ajoutées
            removeShape(index);
            System.out.println("Groupe bien supprimé");

        } else {
            System.out.println("Cette forme n'est pas un groupe");
        }
    }

    // Vérifie si l'ID fourni correspond à un groupe
    public boolean isGroup(int id) {
        return drawing.getShapes().get(id) instanceof Group;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public Drawing getDrawing() {
        return drawing;
    }

    // Retourne les formes d'un groupe
    public List<Shape> getShapesInGroup(int groupId) {
        if (isGroup(groupId)) {
            return ((Group) drawing.getShapes().get(groupId)).getShapes();
        } else {
            return new ArrayList<>(); // Retourne une liste vide si ce n'est pas un groupe
        }
    }

    public void undo(){
        commandManager.undo();
    }

    public void redo(){
        commandManager.redo();
    }
}
