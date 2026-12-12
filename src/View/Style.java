package View;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.nio.file.Path;

public class Style {   // toutes les couleurs au même endroit

    // Page : fond vert clair, marge de 24
    public static final String PAGE = "-fx-background-color: #e8f5ea; -fx-padding: 24;";

    // Cadre blanc à bord vert et coins arrondis
    public static final String CADRE = "-fx-background-color: white; -fx-border-color: #a9c9b4;"
            + "-fx-background-radius: 8; -fx-border-radius: 8;";

    // Grand titre vert foncé
    public static Label titre(String texte) {
        Label l = new Label(texte);
        l.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #14301f;");
        return l;
    }

    // Texte normal, un peu gras
    public static Label texte(String texte) {
        Label l = new Label(texte);
        l.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #14301f;");
        return l;
    }

    // Bouton principal : vert foncé, écriture blanche
    public static Button boutonPrincipal(String texte) {
        Button b = new Button(texte);
        b.setStyle("-fx-background-color: #145332; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-background-radius: 6; -fx-padding: 8 14;");
        return b;
    }

    // Bouton secondaire : blanc avec un bord
    public static Button boutonSecondaire(String texte) {
        Button b = new Button(texte);
        b.setStyle(CADRE + "-fx-text-fill: #14301f; -fx-font-weight: bold; -fx-padding: 8 14;");
        return b;
    }

    // Carte : une boîte blanche qui contient des éléments
    public static VBox carte(Node... elements) {   // "..." = autant d'éléments qu'on veut
        VBox boite = new VBox(6, elements);        // 6 = espace entre eux
        boite.setStyle(CADRE + "-fx-padding: 14;");
        return boite;
    }
    // Va chercher l'image dans le dossier data
    public static Image imageLogo() {
        return new Image(Path.of("data", "icone.jpg").toUri().toString());
    }

    // Prépare le logo à la taille demandée
    public static ImageView logo(double taille) {
        ImageView vue = new ImageView(imageLogo()); // le cadre qui montre l'image
        vue.setFitHeight(taille);                   // sa hauteur
        vue.setPreserveRatio(true);                 // sans la déformer
        return vue;
    }
}