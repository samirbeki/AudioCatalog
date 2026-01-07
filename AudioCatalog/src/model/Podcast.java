package model;

public class Podcast extends AudioItem {
    public Podcast(String title, String author, Genre genre, int duration, int year) {
        super(title, author, genre, duration, year);
    }

    @Override
    public void play() {
        System.out.println("Playing podcast: " + getTitle());
    }
}
