package model;

public class Audiobook extends AudioItem {
    public Audiobook(String title, String author, Genre genre, int duration, int year) {
        super(title, author, genre, duration, year);
    }

    @Override
    public void play() {
        System.out.println("Playing audiobook: " + getTitle());
    }
}
