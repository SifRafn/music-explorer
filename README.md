# MUSIC EXPLORER
A desktop music search and discovery app built with JavaFX. Search for songs, browse album art, play 30 second previews, and save your favorites. It is all backed by the iTunes Search API

## FEATURES
- search any song or artist via the iTunes Search API
- Album art grid - with a custom-styled, click-to-play interface
- Audio previews - click a cover to hear a 30-second clip, click again to stop
- Favorites - star any track to save it locally; favorites persist between sessions via a SQLite database
- Custom theming - built on AtlantaFX with a hand-picked color palette

## TECH STACK
- Java 21
- JavaFX - UI and media playback
- Maven - dependency management and build
- Jackson - JSON parsing
- SQLite (via JDBC) - local favorites storage
- AtlantaFX - modern JavaFX theme, customized with CSS
- iTunes Search API - music search data

## SCREENSHOT
![Music Explorer screenshot](image.png)

## RUNNING IT LOCALLY
requirements: JDK 21+ and Maven

```
git clone https://github.com/SifRafn/music-explorer.git
cd music-explorer
mvn clean compile javafx:run
```

## HOW IT WORKS
- `service/ITunesApiClient` - calls the iTunes Search API and parses results into `Track` objects using Jackson 
- `service/FavoritesManager` - handles saving, removing and loading favorites from a local SQLite database
- `ui/TrackCard` - a custom component representing one search result: album art, title, artist, and a favorite toggle
- `Main` - wires everything together: the search bar, the results grid, and playback via `MediaPlayer`

Search runs on a background `Task` so the UI never freezes while waiting on the network

## WHAT I WOULD ADD NEXT   
- genre/filter options
- Playlists
- Keyboard shortcuts for playback
- release and artist info