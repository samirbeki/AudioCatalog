package model;

public class Song extends AudioItem {
    public Song(String title, String author, Genre genre, int duration, int year) {
        super(title, author, genre, duration, year);
    }

    @Override
    public void play() {
        System.out.println("Playing song: " + getTitle());
    }
}
