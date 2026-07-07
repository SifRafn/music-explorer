package com.Sif.musicexplorer;

import java.io.File;
import java.util.List;

import com.Sif.musicexplorer.model.Track;
import com.Sif.musicexplorer.service.FavoritesManager;
import com.Sif.musicexplorer.service.ITunesApiClient;
import com.Sif.musicexplorer.ui.TrackCard;

import atlantafx.base.theme.PrimerLight;
import atlantafx.base.theme.Styles;
import fr.brouillard.oss.cssfx.CSSFX;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;

public class Main extends Application {

    private final ITunesApiClient apiClient = new ITunesApiClient();
    private final FavoritesManager favoritesManager = new FavoritesManager();
    private MediaPlayer currentPlayer;
    private Track currentlyPlayingTrack;
    private boolean showingFavorites = false;

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        CSSFX.start();
        TextField searchField = new TextField();
        searchField.setPromptText("Search for a song or artist...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button searchButton = new Button("Search");
        searchButton.getStyleClass().add(Styles.ACCENT);
        Button favoritesButton = new Button("♥ Favorites");
        favoritesButton.getStyleClass().add(Styles.ACCENT);

        HBox searchBar = new HBox(10, searchField, searchButton, favoritesButton);
        searchBar.setPadding(new Insets(10));

        FlowPane cardGrid = new FlowPane();
        cardGrid.setHgap(16);
        cardGrid.setVgap(16);
        cardGrid.setPadding(new Insets(16));

        ScrollPane scrollPane = new ScrollPane(cardGrid);
        scrollPane.setFitToWidth(true);

        Label header = new Label("🎵 Music Explorer");
        header.getStyleClass().addAll("title-2", "text", "accent");

        VBox topSection = new VBox(4, header, searchBar);
        topSection.setPadding(new Insets(10, 0, 0, 10));

        BorderPane root = new BorderPane();
        root.setTop(topSection);
        root.setCenter(scrollPane);

        searchButton.setOnAction(e -> {
            searchButton.getStyleClass().add(Styles.ACCENT);
            showingFavorites = false;
            performSearch(searchField.getText(), cardGrid);
        });
        searchField.setOnAction(e -> {
            showingFavorites = false;
            performSearch(searchField.getText(), cardGrid);
        });
        favoritesButton.setOnAction(e -> {

            showingFavorites = true;
            showFavorites(cardGrid);
        });

        Scene scene = new Scene(root, 800, 600);
scene.getStylesheets().add(new File("src/main/resources/custom.css").toURI().toString());
stage.setScene(scene);
stage.setTitle("Music Explorer");
stage.show();
    }

    private void performSearch(String term, FlowPane cardGrid) {
        if (term == null || term.isBlank()) {
            return;
        }

        Task<List<Track>> searchTask = new Task<>() {
            @Override
            protected List<Track> call() throws Exception {
                return apiClient.searchSongs(term);
            }
        };

        searchTask.setOnSucceeded(e -> populateGrid(cardGrid, searchTask.getValue()));
        searchTask.setOnFailed(e -> System.err.println("Search failed: " + searchTask.getException()));

        Thread thread = new Thread(searchTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void showFavorites(FlowPane cardGrid) {
        populateGrid(cardGrid, favoritesManager.getAllFavorites());
    }

    private void populateGrid(FlowPane cardGrid, List<Track> tracks) {
        cardGrid.getChildren().clear();
        for (Track track : tracks) {
            boolean isFavorite = favoritesManager.isFavorite(track.trackId);
            TrackCard card = new TrackCard(track, this::playPreview, isFavorite,
                    t -> toggleFavorite(t, cardGrid));
            cardGrid.getChildren().add(card);
        }
    }

    private void toggleFavorite(Track track, FlowPane cardGrid) {
        if (favoritesManager.isFavorite(track.trackId)) {
            favoritesManager.removeFavorite(track.trackId);
        } else {
            favoritesManager.addFavorite(track);
        }

        if (showingFavorites) {
            showFavorites(cardGrid);
        }
    }

    private void playPreview(Track track) {
        if (currentPlayer != null) {
            currentPlayer.stop();
            currentPlayer.dispose();
            currentPlayer = null;

            if (track == currentlyPlayingTrack) {
                currentlyPlayingTrack = null;
                return;
            }
        }

        if (track.previewUrl == null) {
            System.out.println("No preview available for " + track.trackName);
            return;
        }

        Media media = new Media(track.previewUrl);
        currentPlayer = new MediaPlayer(media);
        currentPlayer.play();
        currentlyPlayingTrack = track;
    }

    public static void main(String[] args) {
        launch(args);
    }
}