package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import model.AudioItem;
import model.Song;
import model.Podcast;
import model.Audiobook;
import model.Album;
import playlist.Playlist;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.Arrays;
import java.util.List;

public class JsonFileManager {
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapterFactory(
                    RuntimeTypeAdapterFactory.of(AudioItem.class, "type")
                            .registerSubtype(Song.class, "Song")
                            .registerSubtype(Podcast.class, "Podcast")
                            .registerSubtype(Audiobook.class, "Audiobook")
                            .registerSubtype(Album.class, "Album")
            )
            .create();


    public static void saveCatalog(List<? extends AudioItem> items, String filename) throws Exception {
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(items, writer);
        }
        catch (Exception e){
            System.out.println("Error while saving catalog");
        }
    }

    public static List<AudioItem> loadCatalog(String filename) throws Exception {
        try (FileReader reader = new FileReader(filename)) {
            AudioItem[] array = gson.fromJson(reader, AudioItem[].class);
            return List.of(array);
        } catch (Exception e){
            System.out.println("Error while loading catalog");
            return null;
        }
    }

    public static void savePlaylist(Playlist playlist, String filename) throws Exception {
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(playlist.getItems(), writer);
        }
        catch (Exception e){
            System.out.println("Error while saving playlist");
        }
    }

    public static Playlist loadPlaylist(String filename, String name) throws Exception {
        try (FileReader reader = new FileReader(filename)) {
            AudioItem[] items = gson.fromJson(reader, AudioItem[].class);
            Playlist playlist = new Playlist(name);
            playlist.addAll(Arrays.asList(items));
            return playlist;
        }
        catch (Exception e) {
            System.out.println("Error while loading catalog");
            return null;
        }
    }
}
