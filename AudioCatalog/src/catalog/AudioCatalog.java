package catalog;

import model.AudioItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AudioCatalog {
    private List<AudioItem> items = new ArrayList<>();

    public void addItem(AudioItem item) { items.add(item); }
    public void removeItem(AudioItem item) { items.remove(item); }
    public void clear() { items.clear(); }
    public void addAll(List<? extends AudioItem> list) { items.addAll(list); }
    public List<AudioItem> getItems() { return items; }

    public boolean exists(AudioItem item) {
        return items.stream().anyMatch(i -> i.getTitle().equalsIgnoreCase(item.getTitle()));
    }

    public AudioItem searchByTitle(String title) {
        return items.stream().filter(i -> i.getTitle().equalsIgnoreCase(title)).findFirst().orElse(null);
    }

    public List<AudioItem> searchByTitleContains(String title) {
        return items.stream().filter(i -> i.getTitle().toLowerCase().contains(title.toLowerCase())).toList();
    }

    public List<AudioItem> filterByAuthor(String author) {
        return items.stream().filter(i -> i.getAuthor().equalsIgnoreCase(author)).toList();
    }

    public List<AudioItem> filterByGenre(model.Genre genre) {
        return items.stream().filter(i -> i.getGenre() == genre).toList();
    }

    public List<AudioItem> filterByYear(int year) {
        return items.stream().filter(i -> i.getYear() == year).toList();
    }

    public void sortByTitle() {
        items.sort(Comparator.comparing(AudioItem::getTitle, String.CASE_INSENSITIVE_ORDER));
    }

    public int getTotalItems() { return items.size(); }

    public int getTotalDuration() { return items.stream().mapToInt(AudioItem::getDuration).sum(); }

    public String getTotalDurationFormatted() {
        int total = getTotalDuration();
        int minutes = total / 60;
        int seconds = total % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
