package com.Sif.musicexplorer.ui;

import java.util.function.Consumer;

import com.Sif.musicexplorer.model.Track;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class TrackCard extends VBox {
    private static final double COVER_SIZE = 140;

    private boolean favorite;
    private final Label star;

    public TrackCard(Track track, Consumer<Track> onPlay, boolean initiallyFavorite, Consumer<Track> onToggleFavorite) {
        this.favorite = initiallyFavorite;

        ImageView cover = new ImageView();
        cover.setFitWidth(COVER_SIZE);
        cover.setFitHeight(COVER_SIZE);
        cover.setPreserveRatio(true);
        cover.setSmooth(true);

        if (track.artworkUrl100 != null && !track.artworkUrl100.isBlank()) {
            String highResUrl = track.artworkUrl100.replace("100x100bb", "300x300bb");
            Image image = new Image(highResUrl, COVER_SIZE, COVER_SIZE, true, true, true);
            image.errorProperty().addListener((obs, was, isError) -> {
                if (isError) {
                    System.err.println("Image failed for '" + track.trackName + "': " + image.getException());
                }
            });
            cover.setImage(image);
        }

        Rectangle clip = new Rectangle(COVER_SIZE, COVER_SIZE);
        clip.setArcWidth(18);
        clip.setArcHeight(18);
        cover.setClip(clip);

        star = new Label();
        star.getStyleClass().add("track-star");
        star.setCursor(Cursor.HAND);
        updateStarIcon();

        star.setOnMouseClicked(e -> {
            e.consume();
            favorite = !favorite;
            updateStarIcon();
            onToggleFavorite.accept(track);
        });

        StackPane coverStack = new StackPane(cover, star);
        StackPane.setAlignment(star, Pos.TOP_RIGHT);
        coverStack.setMaxSize(COVER_SIZE, COVER_SIZE);

        Label title = new Label(track.trackName);
        title.setWrapText(true);
        title.setMaxWidth(COVER_SIZE);
        title.setStyle("-fx-font-weight: bold;");

        Label artist = new Label(track.artistName);
        artist.setWrapText(true);
        artist.setMaxWidth(COVER_SIZE);
        artist.getStyleClass().addAll("text-small", "track-artist");

        VBox infoBox = new VBox(2, title, artist);
        infoBox.getStyleClass().add("track-info");
        infoBox.setMaxWidth(COVER_SIZE);
        infoBox.setPadding(new Insets(6));

        setAlignment(Pos.TOP_CENTER);
        setSpacing(6);
        setPadding(new Insets(10));
        setPrefWidth(COVER_SIZE + 20);
        setCursor(Cursor.HAND);

        getChildren().addAll(coverStack, infoBox);

        setOnMouseClicked(e -> onPlay.accept(track));
    }

    private void updateStarIcon() {
        star.setText(favorite ? "★" : "☆");
        if (favorite) {
            if (!star.getStyleClass().contains("favorited")) {
                star.getStyleClass().add("favorited");
            }
        } else {
            star.getStyleClass().remove("favorited");
        }
    }
}