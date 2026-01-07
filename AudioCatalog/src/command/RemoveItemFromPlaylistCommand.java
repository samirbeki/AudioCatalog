package command;

import model.AudioItem;
import playlist.*;

public class RemoveItemFromPlaylistCommand implements Command {
    private final Playlist playlist;
    private final AudioItem item;

    public RemoveItemFromPlaylistCommand(Playlist playlist, AudioItem item) {
        this.playlist = playlist;
        this.item = item;
    }

    @Override
    public void execute() {
        playlist.removeItem(item);
    }

    @Override
    public void undo() {
        playlist.addItem(item);
    }
}
