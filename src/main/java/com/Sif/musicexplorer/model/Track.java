package com.Sif.musicexplorer.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Track {
    public long trackId;
    public String trackName;
    public String artistName;
    public String collectionName;
    public String artworkUrl100;
    public String previewUrl;

    @Override
    public String toString() {
        return trackName + " — " + artistName + " (" + collectionName + ")";
    }
}