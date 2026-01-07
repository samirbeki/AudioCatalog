package model;

import java.util.List;

public class Album extends AudioItem {
    private List<Song> songs;

    public Album(String title, String author, Genre genre, int year, List<Song> songs) {
        super(title, author, genre, songs.stream().mapToInt(Song::getDuration).sum(), year);
        this.songs = songs;
    }

    public List<Song> getSongs() { return songs; }

    @Override
    public void play() {
        System.out.println("Playing album: " + getTitle());
        songs.forEach(Song::play);
    }

    @Override
    public String toString() {
        return super.toString() + " | Songs: " + songs.size();
    }
}
