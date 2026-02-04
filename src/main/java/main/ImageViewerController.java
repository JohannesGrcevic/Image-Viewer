package main;

import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import utils.ColorSeparator;

import javax.imageio.ImageIO;
import javax.swing.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ResourceBundle;

import static utils.Utils.*;

public class ImageViewerController implements Initializable {

    @FXML
    private BorderPane borderPane;

    @FXML
    private ImageView imageView;

    @FXML
    private MenuItem menuItemGrayscale;

    @FXML
    private ToggleButton showDetailsToggle;

    @FXML
    private ListView<String> imageDetailsListView;

    @FXML
    private Slider hueSlider, saturationSlider, brightnessSlider, contrastSlider;

    @FXML
    private TabPane tabPane;

    @FXML
    private Label noImageWarningLabel;

    private File imageFile;

    private final ColorAdjust colorAdjust = new ColorAdjust();

    private boolean isImageGrayscale = false;
    private double maxImageWidth;
    private double maxImageHeight;

    @FXML
    private void openImage() {
        FileChooser fileChooser = new FileChooser();
        FileChooser.ExtensionFilter filter = new FileChooser.ExtensionFilter("Image Files", "*jpg", "*png", "*jpeg");

        fileChooser.getExtensionFilters().add(filter);
        File file = fileChooser.showOpenDialog(borderPane.getScene().getWindow());

        if (file != null && file.exists() && file.isFile()) {
            imageFile = file;
        }

        if (imageFile == null) return;

        Image image = new Image(String.valueOf(imageFile.toURI()), true);

        imageView.setImage(image);
        noImageWarningLabel.setVisible(false);

        displayImageDetails();
    }

    @FXML
    private void resizeImage() {
        if (imageFile == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error resizing image");
            alert.setHeaderText("No image loaded");
            alert.showAndWait();
            return;
        }

        TextInputDialog imageWidthInput = new TextInputDialog();
        imageWidthInput.setHeaderText("Set Image Width: Current: " + (int)imageView.getFitWidth() + " px" + "│"+ "Max: " + (int)maxImageWidth + " px");
        imageWidthInput.setContentText("Enter Image Width: ");
        double imageWidth = Double.parseDouble(imageWidthInput.showAndWait().orElse("0"));
        TextInputDialog imageHeightInput = new TextInputDialog();
        imageHeightInput.setHeaderText("Set Image Height: Current: " + (int)imageView.getFitHeight() + " px" + "│"+ "Max: " + (int)maxImageHeight + " px");
        imageHeightInput.setContentText("Enter Image Height:");
        double imageHeight = Double.parseDouble(imageHeightInput.showAndWait().orElse("0"));

        if (imageWidth <= 0 || imageHeight <= 0) {
            return;
        }

        imageView.setFitWidth(Math.min(imageWidth, maxImageWidth));
        imageView.setFitHeight(Math.min(imageHeight, maxImageHeight));
    }

    @FXML
    private void createGrayscale() {
        if (imageFile == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error converting to grayscale");
            alert.setHeaderText("No image loaded");
            alert.showAndWait();
            return;
        }

        isImageGrayscale = !isImageGrayscale; // toggle grayscale on and off

        try {
            Image originalImage = new Image(imageFile.toURI().toString(), true);
            WritableImage grayscaleImage = getGrayscaleImage(imageFile);

            imageView.setImage(isImageGrayscale ? grayscaleImage : originalImage);
            menuItemGrayscale.setText(isImageGrayscale ? "Invert Grayscale" : "Make Grayscale");

        } catch (Exception e) {
            System.out.print("Exception: " + e);
        }
    }

    @FXML
    private void displayImageDetails() {
        if (imageFile == null) return;

        imageDetailsListView.getItems().clear();

        showDetailsToggle.setSelected(showDetailsToggle.isSelected()); // Toggle the opposite state
        showDetailsToggle.setText(showDetailsToggle.isSelected() ? "Hide Details" : "Show Details");
        imageDetailsListView.setDisable(!showDetailsToggle.isSelected());

        if (showDetailsToggle.isSelected()) {
            double fileSize = getFileSizeMegabytes(imageFile.toPath());
            imageDetailsListView.getItems().addAll("Filename: " + imageFile.getName(),
                "File size: " + truncateToTwoDecimalPlaces(fileSize) + " MB",
                "Filepath: " + imageFile.getPath());
        } else {
            imageDetailsListView.getItems().clear();
        }
    }

    @FXML
    private void adjustHue() {
        colorAdjust.setHue(hueSlider.getValue());
        imageView.setEffect(colorAdjust);
    }

    @FXML
    private void adjustSaturation() {
        colorAdjust.setSaturation(saturationSlider.getValue());
        imageView.setEffect(colorAdjust);
    }

    @FXML
    private void adjustBrightness() {
        colorAdjust.setBrightness(brightnessSlider.getValue());
        imageView.setEffect(colorAdjust);
    }

    @FXML
    private void adjustContrast() {
        colorAdjust.setContrast(contrastSlider.getValue());
        imageView.setEffect(colorAdjust);
    }

    @FXML
    private void displayRGBChannels() {
        if (imageFile == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("RGB Channels");
            alert.setHeaderText("No image loaded");
            alert.setContentText("Open an image first, then try displaying RGB channels.");
            alert.showAndWait();
            return;
        }

        Tab redChannelTab = new Tab("Red");
        Tab greenChannelTab = new Tab("Green");
        Tab blueChannelTab = new Tab("Blue");

        ColorSeparator colorSeparator = new ColorSeparator(imageView.getImage());

        ImageView redView = new ImageView(colorSeparator.getRedChannel());
        ImageView greenView = new ImageView(colorSeparator.getGreenChannel());
        ImageView blueView = new ImageView(colorSeparator.getBlueChannel());

        for (ImageView imageView : new ImageView[] { redView, greenView, blueView }) {
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            imageView.fitWidthProperty().bind(tabPane.widthProperty().subtract(30));
            imageView.fitHeightProperty().bind(tabPane.heightProperty().subtract(60));
        }

        redChannelTab.setContent(redView);
        greenChannelTab.setContent(greenView);
        blueChannelTab.setContent(blueView);

        tabPane.getTabs().setAll(redChannelTab, greenChannelTab, blueChannelTab);

        // Add a close tab context menu to each tab
        tabPane.getTabs().forEach(tab -> {
            ContextMenu contextMenu = new ContextMenu();
            MenuItem closeItem = new MenuItem();
            closeItem.setText("Close");
            closeItem.setOnAction(actionEvent -> tabPane.getTabs().remove(tab));
            contextMenu.getItems().add(closeItem);
            tab.setContextMenu(contextMenu);
            tab.setClosable(false);
        });
    }

    @FXML
    private void displayColourHistogram() {
        if (imageFile == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Color Histogram");
            alert.setHeaderText("No image loaded");
            alert.setContentText("Open an image first, then try displaying the colour histogram.");
            alert.showAndWait();
            return;
        }

        Stage histogramStage = new Stage();
        histogramStage.setTitle("Colour Histogram - " + imageFile.getName());

        TextArea textArea = new TextArea();
        textArea.setEditable(false);
        textArea.setWrapText(true);

        int width = (int) imageView.getFitWidth();
        int height = (int) imageView.getFitHeight();

        StringBuilder histogram = new StringBuilder();
        histogram.append("COLOUR HISTOGRAM\n\n");
        histogram.append("Image: ").append(imageFile.getName()).append("\n");
        histogram.append("Size: ").append(width).append(" x ").append(height).append("\n");
        histogram.append("Total pixels: ").append(width * height).append("\n\n");

        histogram.append("Colour Distribution:\n\n");

        int samples = 0;
        int redCount = 0, greenCount = 0, blueCount = 0;

        PixelReader reader = imageView.getImage().getPixelReader();
        for (int y = 0; y < height; y += 10) {
            for (int x = 0; x < width; x += 10) {
                Color color = reader.getColor(x, y);

                double r = color.getRed();
                double g = color.getGreen();
                double b = color.getBlue();

                if (r > g && r > b) redCount++;
                else if (g > r && g > b) greenCount++;
                else if (b > r && b > g) blueCount++;

                samples++;
            }
        }

        histogram.append(String.format("Red dominant:   %d pixels (%.1f%%)\n",
                redCount, (redCount * 100.0 / samples)));
        histogram.append(String.format("Green dominant: %d pixels (%.1f%%)\n",
                greenCount, (greenCount * 100.0 / samples)));
        histogram.append(String.format("Blue dominant:  %d pixels (%.1f%%)\n",
                blueCount, (blueCount * 100.0 / samples)));

        textArea.setText(histogram.toString());

        ScrollPane scrollPane = new ScrollPane(textArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        Scene scene = new Scene(scrollPane, 400, 300);
        histogramStage.setScene(scene);
        histogramStage.show();
    }

    @FXML
    private void quitApplication() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quit Application");
        alert.setHeaderText("Are you sure you want to quit?");
        alert.showAndWait();
        if (alert.getResult() != ButtonType.OK) return;

        System.exit(0);
    }

    @FXML
    private void saveImage() throws IOException {
        if (imageFile == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialFileName(imageFile.getName());
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        File file = fileChooser.showSaveDialog(borderPane.getScene().getWindow()); // Select a location to save the image

        if (file == null) return; // Don't save if the user cancelled

        String lowerCaseFilename = file.getName().toLowerCase();
        String fileExtensionFormat;
        if (lowerCaseFilename.endsWith(".png")) {
            fileExtensionFormat = "png";
        } else if (lowerCaseFilename.endsWith(".jpg") || lowerCaseFilename.endsWith(".jpeg")) {
            fileExtensionFormat = "jpg";
        } else {
            // User typed no extension -> default to PNG and append it
            fileExtensionFormat = "png";
            file = new File(file.getParentFile(), file.getName() + ".png");
        }

        // Snapshot the original image at original resolution (no upscale blur)
        Image originalImage = new Image(imageFile.toURI().toString());

        ImageView offscreenImageView = new ImageView(originalImage);
        offscreenImageView.setPreserveRatio(true);
        offscreenImageView.setSmooth(true);
        offscreenImageView.setEffect(colorAdjust); // same effect you apply to the on-screen ImageView

        if (isImageGrayscale) {
            offscreenImageView.setImage(getGrayscaleImage(imageFile));
        }

        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(offscreenImageView.snapshot(new SnapshotParameters(), null), null);

        // JPEG can't store alpha; flatten to a white background
        if ("jpg".equals(fileExtensionFormat) && bufferedImage.getColorModel().hasAlpha()) {
            BufferedImage rgb = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = rgb.createGraphics();
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
            g.drawImage(bufferedImage, 0, 0, null);
            g.dispose();
            bufferedImage = rgb;
        }

        if (ImageIO.write(bufferedImage, fileExtensionFormat, file)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Image saved successfully");
            alert.setHeaderText("Image saved as: " + file.getName() + " " + "(" + truncateToTwoDecimalPlaces(getFileSizeMegabytes(file.toPath())) + " MB)");
            alert.showAndWait();
        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error saving image: " + file.getName());
            alert.setHeaderText("An error occurred while saving the image");
            alert.showAndWait();
        }
    }

    @FXML
    private void loadAboutPage() {
        try {
            Desktop.getDesktop().browse(new URL("https://github.com/JohannesGrcevic/Image-Viewer").toURI());
        } catch (IOException | URISyntaxException e) {
            System.out.println("Error opening about page" + e);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        imageDetailsListView.setDisable(true);

        maxImageWidth = imageView.getFitWidth() + 20.0;
        maxImageHeight = imageView.getFitHeight();

        hueSlider.valueProperty().addListener((observable, oldValue, newValue) -> adjustHue());
        saturationSlider.valueProperty().addListener((observable, oldValue, newValue) -> adjustSaturation());
        brightnessSlider.valueProperty().addListener((observable, oldValue, newValue) -> adjustBrightness());
        contrastSlider.valueProperty().addListener((observable, oldValue, newValue) -> adjustContrast());
    }
}
