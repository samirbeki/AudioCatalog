package playlist;

import model.AudioItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Playlist {
    private String name;
    private List<AudioItem> items = new ArrayList<>();

    public Playlist(String name) { this.name = name; }

    public void addItem(AudioItem item) { items.add(item); }
    public void removeItem(AudioItem item) { items.remove(item); }
    public void addAll(List<AudioItem> list) { items.addAll(list); }

    public List<AudioItem> getItems() { return items; }
    public String getName() { return name; }

    public void sortByTitle() {
        items.sort(Comparator.comparing(AudioItem::getTitle, String.CASE_INSENSITIVE_ORDER));
    }

    public AudioItem searchByTitle(String title) {
        return items.stream()
                .filter(i -> i.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
    }

    public List<AudioItem> searchByTitleContains(String text) {
        return items.stream()
                .filter(i -> i.getTitle().toLowerCase().contains(text.toLowerCase()))
                .toList();
    }

    @Override
    public String toString() {
        return name + " | Items: " + items.size();
    }
}
