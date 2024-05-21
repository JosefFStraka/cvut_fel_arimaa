package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.Settings;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GamePiece extends StackPane {
    private final PlayerColor color;
    private final GamePieceType type;
    public PlayerColor getColor() {
        return color;
    }

    private ImageView imageView;
    public GamePiece(PlayerColor color, GamePieceType type) {
        super();
        this.color = color;
        this.type = type;

        imageView = new ImageView();
        getChildren().add(imageView);

        fetchImage();
        imageView.setFitWidth(Settings.TILE_SIZE);
        imageView.setFitHeight(Settings.TILE_SIZE);
    }

    private void fetchImage() {
        String imgPath = "/dev/m4gicpi3/arimma/assets/images/" + getColor().getLongString() + type.getName() + ".png";
        try (InputStream is = getClass().getResourceAsStream(imgPath)) {
            if (is != null) {
                Image img = new Image(is);
                imageView.setImage(img);
            } else {
                Logger.getGlobal().log(Level.SEVERE,"Failed to get resource: "+imgPath);
            }
        } catch (Exception e) {
            Logger.getGlobal().log(Level.SEVERE,"GamePiece.fetchImage", e);
        }
    }
}
