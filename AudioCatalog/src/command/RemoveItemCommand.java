package command;

import catalog.AudioCatalog;
import model.AudioItem;

public class RemoveItemCommand implements Command {
    private AudioCatalog catalog;
    private AudioItem item;

    public RemoveItemCommand(AudioCatalog catalog, AudioItem item) {
        this.catalog = catalog;
        this.item = item;
    }

    @Override
    public void execute() {
        catalog.removeItem(item);
    }

    @Override
    public void undo() {
        catalog.addItem(item);
    }
}
