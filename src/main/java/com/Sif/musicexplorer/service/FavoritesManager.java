package com.Sif.musicexplorer.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.Sif.musicexplorer.model.Track;

public class FavoritesManager {
    private static final String DB_URL = "jdbc:sqlite:favorites.db";

    public FavoritesManager() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS favorites (
                    track_id INTEGER PRIMARY KEY,
                    track_name TEXT,
                    artist_name TEXT,
                    collection_name TEXT,
                    artwork_url TEXT,
                    preview_url TEXT
                )
            """);
        } catch (SQLException e) {
            throw new RuntimeException("Could not initialize favorites database", e);
        }
    }

    public boolean isFavorite(long trackId) {
        String sql = "SELECT 1 FROM favorites WHERE track_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, trackId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not check favorite status", e);
        }
    }

    public void addFavorite(Track track) {
        String sql = """
            INSERT OR REPLACE INTO favorites
            (track_id, track_name, artist_name, collection_name, artwork_url, preview_url)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, track.trackId);
            ps.setString(2, track.trackName);
            ps.setString(3, track.artistName);
            ps.setString(4, track.collectionName);
            ps.setString(5, track.artworkUrl100);
            ps.setString(6, track.previewUrl);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save favorite", e);
        }
    }

    public void removeFavorite(long trackId) {
        String sql = "DELETE FROM favorites WHERE track_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, trackId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not remove favorite", e);
        }
    }

    public List<Track> getAllFavorites() {
        List<Track> favorites = new ArrayList<>();
        String sql = "SELECT * FROM favorites ORDER BY track_name";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Track track = new Track();
                track.trackId = rs.getLong("track_id");
                track.trackName = rs.getString("track_name");
                track.artistName = rs.getString("artist_name");
                track.collectionName = rs.getString("collection_name");
                track.artworkUrl100 = rs.getString("artwork_url");
                track.previewUrl = rs.getString("preview_url");
                favorites.add(track);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load favorites", e);
        }
        return favorites;
    }
}