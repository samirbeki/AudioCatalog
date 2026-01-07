package command;

import catalog.AudioCatalog;
import model.AudioItem;

public class AddItemCommand implements Command {
    private AudioCatalog catalog;
    private AudioItem item;

    public AddItemCommand(AudioCatalog catalog, AudioItem item) {
        this.catalog = catalog;
        this.item = item;
    }

    @Override
    public void execute() {
        catalog.addItem(item);
    }

    @Override
    public void undo() {
        catalog.removeItem(item);
    }
}
