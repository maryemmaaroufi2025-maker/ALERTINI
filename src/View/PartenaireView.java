package View;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.layout.*;
import javafx.beans.Observable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class PartenaireView extends BorderPane {
    private final ImageView apercu = new ImageView();
    private final Button choisirPhoto = new Button("Choisir une photo…");
    private final VBox publications = new VBox(10);
    private final TextField titre = new TextField();
    private final TextField telephone = new TextField();
    private final TextField email = new TextField();
    private final TextField site = new TextField();
    private final TextField prix = new TextField();
    private final ComboBox<String> lieu = new ComboBox<>();
    private final ToggleGroup types = new ToggleGroup();
    private final DatePicker debut = new DatePicker(LocalDate.now());
    private final DatePicker fin = new DatePicker();
    private final Label message = new Label();
    private final VBox carteApercu = new VBox();
    private final Image logoParDefaut = new Image(ressource("logo.jpg"));
    private final ScrollPane saisie = new ScrollPane();
    private final GridPane colonnes = new GridPane();
    private final VBox formulaire = new VBox(12);

    public PartenaireView() {
        getStyleClass().add("partenaire");
        getStylesheets().add(ressource("partenaire.css"));
        HBox barre = new HBox(10, symboleLogo(), label("ALERTINI", "marque"));
        barre.setAlignment(Pos.CENTER_LEFT);
        barre.getStyleClass().add("barre");
        setTop(barre);

        VBox catalogue = new VBox(10, label("Mes annonces", "section"),
                offreFixe("Kit solaire résidentiel", "Produit", "Ariana", "solaire.jpg",
                        "+216 XX XXX 001", "solaire.example"),
                offreFixe("Dépannage électroménager", "Service", "Tunis", "depannage.jpg",
                        "+216 XX XXX 002", "depannage.example"),
                offreFixe("Lampe rechargeable de secours", "Produit", "Ben Arous", "lampe.jpg",
                        "+216 XX XXX 003", "eclairage.example"),
                offreFixe("Entretien de panneaux photovoltaïques", "Service", "Sfax", "solaire.jpg",
                        "+216 XX XXX 004", "entretien.example"),
                offreFixe("Diagnostic de lave-linge", "Service", "Sousse", "depannage.jpg",
                        "+216 XX XXX 005", "diagnostic.example"),
                offreFixe("Location de lanternes rechargeables", "Service", "Nabeul", "lampe.jpg",
                        "+216 XX XXX 006", "location.example"),
                publications);
        catalogue.getStyleClass().add("panneau");
        construireFormulaire();
        colonnes.setHgap(18);
        colonnes.setVgap(18);
        ScrollPane liste = new ScrollPane(catalogue);
        liste.setFitToWidth(true);
        liste.setMinHeight(100);
        saisie.setContent(formulaire);
        saisie.setFitToWidth(true);
        saisie.setMinHeight(100);
        GridPane.setVgrow(liste, Priority.ALWAYS);
        GridPane.setVgrow(saisie, Priority.ALWAYS);
        colonnes.add(liste, 0, 0);
        colonnes.add(saisie, 1, 0);
        formulaire.setMaxHeight(Region.USE_PREF_SIZE);
        adapterLargeur(getWidth() < 820);
        widthProperty().addListener((obs, avant, apres) -> {
            if ((avant.doubleValue() < 820) != (apres.doubleValue() < 820))
                adapterLargeur(apres.doubleValue() < 820);
        });
        VBox contenu = new VBox(18, label("Espace partenaire", "titre"), colonnes);
        contenu.setPadding(new Insets(24));
        VBox.setVgrow(colonnes, Priority.ALWAYS);
        setCenter(contenu);
    }

    private void adapterLargeur(boolean etroit) {
        colonnes.getColumnConstraints().clear();
        ColumnConstraints gauche = new ColumnConstraints();
        gauche.setPercentWidth(etroit ? 100 : 53);
        colonnes.getColumnConstraints().add(gauche);
        if (!etroit) {
            ColumnConstraints droite = new ColumnConstraints();
            droite.setPercentWidth(47);
            colonnes.getColumnConstraints().add(droite);
        }
        GridPane.setColumnIndex(saisie, etroit ? 0 : 1);
        GridPane.setRowIndex(saisie, etroit ? 1 : 0);
    }

    private void construireFormulaire() {
        formulaire.getStyleClass().add("panneau");
        RadioButton produit = new RadioButton("Produit");
        RadioButton service = new RadioButton("Service");
        produit.setToggleGroup(types);
        service.setToggleGroup(types);
        produit.setSelected(true);
        lieu.getItems().addAll("Ariana", "Béja", "Ben Arous", "Bizerte", "Gabès", "Gafsa",
                "Jendouba", "Kairouan", "Kasserine", "Kébili", "Le Kef", "Mahdia", "La Manouba",
                "Médenine", "Monastir", "Nabeul", "Sfax", "Sidi Bouzid", "Siliana", "Sousse",
                "Tataouine", "Tozeur", "Tunis", "Zaghouan");
        lieu.setValue("Ariana");
        lieu.setMaxWidth(Double.MAX_VALUE);
        // La saisie par calendrier évite de publier une date mal interprétée.
        debut.setEditable(false);
        fin.setEditable(false);
        debut.setMaxWidth(Double.MAX_VALUE);
        fin.setMaxWidth(Double.MAX_VALUE);
        choisirPhoto.setOnAction(e -> selectionnerPhoto());
        apercu.setFitWidth(104);
        apercu.setFitHeight(72);
        apercu.setPreserveRatio(true);
        apercu.visibleProperty().bind(apercu.imageProperty().isNotNull());
        apercu.managedProperty().bind(apercu.visibleProperty());
        HBox photo = new HBox(12, choisirPhoto, apercu);
        photo.setAlignment(Pos.CENTER_LEFT);
        telephone.setPromptText("+216 …");
        email.setPromptText("contact@exemple.tn");
        site.setPromptText("www.exemple.tn");
        VBox contact = new VBox(8, label("Contact du partenaire", "sous-titre"),
                label("Renseigne les coordonnées à afficher sur cette annonce.", "zone"),
                champ("Téléphone", telephone), champ("E-mail", email), champ("Site web", site));
        contact.getStyleClass().add("contact");
        Button publier = new Button("Publier l’annonce");
        publier.setMaxWidth(Double.MAX_VALUE);
        publier.getStyleClass().add("primaire");
        publier.setOnAction(e -> publier());
        message.setWrapText(true);
        formulaire.getChildren().addAll(label("Nouvelle annonce", "section"),
                new HBox(20, produit, service), champ("Titre de l’annonce", titre),
                champ("Gouvernorat", lieu), champ("Prix en DT · facultatif", prix),
                champ("Début de diffusion", debut), champ("Fin de diffusion", fin), label("Photo de l’annonce · facultative", "champ"), photo, contact,
                label("Aperçu avant publication", "section"), carteApercu, publier, message);
        // Une modification de la saisie reconstruit uniquement la carte de prévisualisation.
        for (Observable valeur : new Observable[] { titre.textProperty(), prix.textProperty(),
                telephone.textProperty(), email.textProperty(), site.textProperty(),
                lieu.valueProperty(), types.selectedToggleProperty(), debut.valueProperty(),
                fin.valueProperty(), apercu.imageProperty() }) {
            valeur.addListener(observable -> actualiserApercu());
        }
        actualiserApercu();
    }

    private void selectionnerPhoto() {
        Image photo = lirePhoto();
        if (photo == null) return;
        apercu.setImage(photo);
        choisirPhoto.setText("Changer la photo…");
        message.setText("");
    }

    private Image lirePhoto() {
        FileChooser choix = new FileChooser();
        choix.setTitle("Photo de l’annonce");
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Images JPEG ou PNG", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        File fichier = choix.showOpenDialog(getScene().getWindow());
        if (fichier == null) return null;

        // La miniature est gardée en mémoire et appartient ensuite à la carte publiée.
        try (InputStream flux = Files.newInputStream(fichier.toPath())) {
            Image photo = new Image(flux, 640, 640, true, true);
            if (photo.isError() || photo.getWidth() <= 0 || photo.getHeight() <= 0)
                throw new IOException("Image illisible");
            return photo;
        } catch (IOException | IllegalArgumentException ex) {
            Alert erreur = new Alert(Alert.AlertType.ERROR, "Photo illisible. Choisis une image JPEG ou PNG.");
            erreur.initOwner(getScene().getWindow());
            erreur.showAndWait();
            return null;
        }
    }

    private void publier() {
        String nom = titre.getText().strip();
        if (nom.isEmpty()) { message.setText("Indique un titre pour ton annonce."); titre.requestFocus(); return; }
        if (debut.getValue() == null || fin.getValue() == null || fin.getValue().isBefore(debut.getValue())) {
            message.setText("Choisis une période dont la fin est égale ou postérieure au début.");
            return;
        }
        String montant = prix.getText().strip();
        if (!montant.isEmpty() && !montant.matches("[0-9]+([.,][0-9]{1,3})?")) {
            message.setText("Indique un prix positif ou nul, par exemple 125,500."); return;
        }
        HBox nouvelle = carteSaisie(true);
        // Cette liste commence après les six cartes permanentes.
        publications.getChildren().add(0, nouvelle);
        message.setText("« " + nom + " » publiée sous les six annonces permanentes.");
        titre.clear(); prix.clear(); fin.setValue(null);
        telephone.clear(); email.clear(); site.clear();
        apercu.setImage(null);
        choisirPhoto.setText("Choisir une photo…");
    }

    private void actualiserApercu() {
        carteApercu.getChildren().setAll(carteSaisie(false));
    }

    // L’aperçu et la publication partagent exactement la même présentation.
    private HBox carteSaisie(boolean publiee) {
        String nom = titre.getText().strip();
        String montant = prix.getText().strip();
        String detail = "";
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (debut.getValue() != null) detail = "Du " + format.format(debut.getValue());
        if (fin.getValue() != null) detail += " au " + format.format(fin.getValue());
        if (!montant.isEmpty()) detail += (detail.isBlank() ? "" : " · ") + montant.replace('.', ',') + " DT";
        RadioButton choix = (RadioButton) types.getSelectedToggle();
        String type = choix == null ? "Produit" : choix.getText();
        Image photo = apercu.getImage() == null ? logoParDefaut : apercu.getImage();
        return carte(nom.isEmpty() ? "Titre de l’annonce" : nom, type, lieu.getValue(), photo, detail.strip(),
                publiee ? this::remplacerPhoto : null,
                contactAffiche("Téléphone", telephone), contactAffiche("E-mail", email),
                contactAffiche("Site web", site));
    }

    private static String contactAffiche(String nom, TextField champ) {
        String valeur = champ.getText().strip();
        return valeur.isEmpty() ? "" : nom + " · " + valeur;
    }

    private static VBox champ(String nom, Control controle) {
        Label etiquette = label(nom, "champ");
        etiquette.setLabelFor(controle);
        return new VBox(4, etiquette, controle);
    }

    // Les coordonnées des offres de démonstration sont fictives.
    private static HBox offreFixe(String titre, String type, String zone, String photo,
                                  String telephone, String domaine) {
        return carte(titre, type, zone, new Image(ressource(photo)), "", null,
                "Tél. · " + telephone, "E-mail · contact@" + domaine, "Site web · www." + domaine);
    }

    private static HBox carte(String titre, String type, String zone, Image photo, String detail,
                              java.util.function.Consumer<ImageView> remplacer, String... contacts) {
        VBox texte = new VBox(5, label(type, "type"), label(titre, "nom"), label(zone, "zone"));
        if (!detail.isEmpty()) texte.getChildren().add(label(detail, "zone"));
        for (String contact : contacts) {
            if (!contact.isEmpty()) texte.getChildren().add(label(contact, "coordonnee"));
        }
        HBox carte = new HBox(14);
        ImageView vignette = new ImageView();
        cadrer(vignette, photo);
        if (remplacer != null) {
            Button modifier = new Button("Modifier la photo");
            modifier.setOnAction(e -> remplacer.accept(vignette));
            texte.getChildren().add(modifier);
        }
        carte.getChildren().add(vignette);
        carte.getChildren().add(texte);
        texte.setMinWidth(0);
        HBox.setHgrow(texte, Priority.ALWAYS);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.getStyleClass().add("carte");
        return carte;
    }

    private void remplacerPhoto(ImageView cible) {
        Image candidate = lirePhoto();
        if (candidate == null) return;
        ImageView miniature = new ImageView();
        cadrer(miniature, candidate);
        ButtonType appliquer = new ButtonType("Remplacer", ButtonBar.ButtonData.OK_DONE);
        Alert dialogue = new Alert(Alert.AlertType.CONFIRMATION, "", appliquer, ButtonType.CANCEL);
        dialogue.initOwner(getScene().getWindow());
        dialogue.setTitle("Modifier la photo");
        dialogue.setHeaderText("Utiliser cette photo pour l’annonce ?");
        dialogue.getDialogPane().setContent(miniature);
        if (dialogue.showAndWait().orElse(ButtonType.CANCEL) == appliquer) {
            cadrer(cible, candidate);
        }
    }

    private static void cadrer(ImageView vignette, Image photo) {
        // Même cadrage pour une image verticale, horizontale ou carrée.
        double ratio = 104.0 / 72;
        double w = Math.min(photo.getWidth(), photo.getHeight() * ratio);
        double h = w / ratio;
        vignette.setImage(photo);
        vignette.setViewport(new Rectangle2D((photo.getWidth()-w)/2, (photo.getHeight()-h)/2, w, h));
        vignette.setFitWidth(104);
        vignette.setFitHeight(72);
    }

    private static Label label(String texte, String style) {
        Label label = new Label(texte);
        label.setWrapText(true);
        label.getStyleClass().add(style);
        return label;
    }

    private static String ressource(String nom) {
        return Objects.requireNonNull(PartenaireView.class.getResource("/View/partenaire/" + nom), nom).toExternalForm();
    }

    // Le fond clair du JPEG devient transparent pour laisser apparaître la barre verte.
    private static Node symboleLogo() {
        Image original = new Image(ressource("logo.jpg"), 160, 160, true, true);
        int largeur = (int) original.getWidth();
        int hauteur = (int) original.getHeight();
        WritableImage detoure = new WritableImage(largeur, hauteur);
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                Color c = original.getPixelReader().getColor(x, y);
                double alpha = Math.min(1, Math.max(0, (0.92 - c.getRed()) / 0.3));
                detoure.getPixelWriter().setColor(x, y,
                        Color.color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            }
        }
        ImageView vue = new ImageView(detoure);
        // Isoler le symbole : le nom de la marque est écrit à sa droite.
        vue.setViewport(new Rectangle2D(largeur * .29, hauteur * .20, largeur * .42, hauteur * .48));
        vue.setFitHeight(42);
        vue.setPreserveRatio(true);
        return vue;
    }
}
