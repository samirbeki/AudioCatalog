package command;

import model.AudioItem;
import playlist.*;

public class AddItemToPlaylistCommand implements Command {
    private final Playlist playlist;
    private final AudioItem item;

    public AddItemToPlaylistCommand(Playlist playlist, AudioItem item) {
        this.playlist = playlist;
        this.item = item;
    }

    @Override
    public void execute() {
        playlist.addItem(item);
    }

    @Override
    public void undo() {
        playlist.removeItem(item);
    }
}
