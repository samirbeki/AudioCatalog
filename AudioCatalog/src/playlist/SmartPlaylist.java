package playlist;

import model.AudioItem;
import model.Genre;
import java.util.List;
import java.util.stream.Collectors;

public class SmartPlaylist extends Playlist {
    private Genre genre;

    public SmartPlaylist(String name, Genre genre, List<AudioItem> items) {
        super(name);
        this.genre = genre;
        if (items != null) {
            getItems().addAll(items.stream().filter(i -> i.getGenre() == genre).collect(Collectors.toList()));
        }
    }
}
