package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.GamePieceType;
import dev.m4gicpi3.arimma.Enums.PlayerColor;
import dev.m4gicpi3.arimma.Settings;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GamePiece extends ImageView {
    private final PlayerColor color;
    private final GamePieceType type;
    public PlayerColor getColor() {
        return color;
    }

    public GamePiece(PlayerColor color, GamePieceType type) {
        super();
        this.color = color;
        this.type = type;
        fetchImage();
        this.setFitWidth(Settings.TILE_SIZE);
        this.setFitHeight(Settings.TILE_SIZE);
    }

    private void fetchImage() {
        String imgPath = "/dev/m4gicpi3/arimma/assets/images/" + getColor().getLongString() + type.getName() + ".png";
        try (InputStream is = getClass().getResourceAsStream(imgPath)) {
            if (is != null) {
                Image img = new Image(is);
                this.setImage(img);
            } else {
                Logger.getGlobal().log(Level.SEVERE,"Failed to get resource: "+imgPath);
            }
        } catch (Exception e) {
            Logger.getGlobal().log(Level.SEVERE,"GamePiece.fetchImage", e);
        }
    }
}
