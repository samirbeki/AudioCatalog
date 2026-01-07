package model;

public abstract class AudioItem implements Playable {
    private String title;
    private String author;
    private Genre genre;
    private int duration;
    private int year;

    public AudioItem(String title, String author, Genre genre, int duration, int year) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.duration = duration;
        this.year = year;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Genre getGenre() { return genre; }
    public int getDuration() { return duration; }
    public int getYear() { return year; }

    public String getFormattedDuration() {
        int minutes = duration / 60;
        int seconds = duration % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return title + " | " + author + " | " + genre + " | " + getFormattedDuration() + " | " + year;
    }
}
