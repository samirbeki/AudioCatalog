package menu;

import catalog.AudioCatalog;
import command.*;
import model.*;
import playlist.*;
import persistence.JsonFileManager;

import java.util.*;

public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final AudioCatalog catalog = new AudioCatalog();
    private final Map<String, Playlist> playlists = new HashMap<>();
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void run() {
        boolean running = true;
        while (running) {
            showMenu();
            String choice = scanner.nextLine();
            switch (choice) {
                // КАТАЛОГ
                case "1" -> addItemToCatalog();
                case "2" -> removeItemFromCatalog();
                case "3" -> searchCatalog();
                case "4" -> sortCatalog();
                case "5" -> showCatalog();
                case "6" -> showCatalogStats();
                case "7" -> saveCatalog();
                case "8" -> loadCatalog();

                // ПЛЕЙЛИСТ
                case "9" -> createPlaylist();
                case "10" -> addItemToPlaylist();
                case "11" -> removeItemFromPlaylist();
                case "12" -> sortPlaylist();
                case "13" -> showPlaylist();
                case "14" -> savePlaylist();
                case "15" -> loadPlaylist();

                // Undo / Redo
                case "16" -> undo();
                case "17" -> redo();

                case "0" -> running = false;
                default -> System.out.println("Невалиден избор!");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n================== AUDIO CATALOG MENU ==================");
        System.out.println("КАТАЛОГ:");
        System.out.println(" 1. Добавяне на обект в каталог");
        System.out.println(" 2. Изтриване на обект от каталог");
        System.out.println(" 3. Търсене / филтриране на обекти");
        System.out.println(" 4. Сортиране на обекти по заглавие");
        System.out.println(" 5. Показване на целия каталог");
        System.out.println(" 6. Статистики на каталога");
        System.out.println(" 7. Запис на каталог в JSON");
        System.out.println(" 8. Зареждане на каталог от JSON");

        System.out.println("\nПЛЕЙЛИСТ:");
        System.out.println(" 9. Създаване на нов плейлист");
        System.out.println("10. Добавяне на обекти в плейлист");
        System.out.println("11. Триене на обекти от плейлист");
        System.out.println("12. Сортиране на обекти в плейлист по заглавие");
        System.out.println("13. Показване на плейлист");
        System.out.println("14. Запис на плейлист в JSON");
        System.out.println("15. Зареждане на плейлист от JSON");

        System.out.println("\nUndo / Redo:");
        System.out.println("16. Undo");
        System.out.println("17. Redo");

        System.out.println("\n0. Изход");
        System.out.print("Избери опция: ");
    }

    // ================= КАТАЛОГ =================
    private void addItemToCatalog() {
        try {
            System.out.print("Тип (1=Song,2=Podcast,3=Audiobook,4=Album): ");
            String type = scanner.nextLine();
            System.out.print("Заглавие: "); String title = scanner.nextLine();
            System.out.print("Автор: "); String author = scanner.nextLine();
            System.out.print("Жанр (POP,ROCK,JAZZ): "); Genre genre = Genre.valueOf(scanner.nextLine().toUpperCase());
            System.out.print("Продължителност в сек: "); int duration = Integer.parseInt(scanner.nextLine());
            System.out.print("Година: "); int year = Integer.parseInt(scanner.nextLine());

            AudioItem item = switch (type) {
                case "1" -> new Song(title, author, genre, duration, year);
                case "2" -> new Podcast(title, author, genre, duration, year);
                case "3" -> new Audiobook(title, author, genre, duration, year);
                case "4" -> new Album(title, author, genre, year, new ArrayList<>());
                default -> null;
            };

            if (item != null && !catalog.exists(item)) {
                Command cmd = new AddItemCommand(catalog, item);
                cmd.execute();
                undoStack.push(cmd);
                redoStack.clear();
                System.out.println("Добавено: " + item.getTitle());
            } else {
                System.out.println("Обектът вече съществува или е невалиден!");
            }
        } catch (Exception e) {
            System.out.println("Грешка при добавяне: " + e.getMessage());
        }
    }

    private void removeItemFromCatalog() {
        System.out.print("Заглавие на обекта за изтриване: ");
        String title = scanner.nextLine();
        AudioItem item = catalog.searchByTitle(title);
        if (item != null) {
            Command cmd = new RemoveItemCommand(catalog, item);
            try {
                cmd.execute();
                undoStack.push(cmd);
                redoStack.clear();
                System.out.println("Изтрито: " + item.getTitle());
            } catch (Exception e) {
                System.out.println("Грешка при изтриване: " + e.getMessage());
            }
        } else System.out.println("Не е намерен обект с това заглавие.");
    }

    private void searchCatalog() {
        System.out.print("Търсене по (1=Заглавие,2=Автор,3=Жанр,4=Година): ");
        String choice = scanner.nextLine();
        List<AudioItem> results = switch (choice) {
            case "1" -> { System.out.print("Заглавие: "); String t = scanner.nextLine(); yield catalog.searchByTitleContains(t); }
            case "2" -> { System.out.print("Автор: "); String a = scanner.nextLine(); yield catalog.filterByAuthor(a); }
            case "3" -> { System.out.print("Жанр (POP,ROCK,JAZZ): "); Genre g = Genre.valueOf(scanner.nextLine().toUpperCase()); yield catalog.filterByGenre(g); }
            case "4" -> { System.out.print("Година: "); int y = Integer.parseInt(scanner.nextLine()); yield catalog.filterByYear(y); }
            default -> new ArrayList<>();
        };
        if (results.isEmpty()) System.out.println("Няма намерени обекти.");
        else results.forEach(System.out::println);
    }

    private void sortCatalog() {
        catalog.sortByTitle();
        System.out.println("Каталогът е сортиран по заглавие.");
    }

    private void showCatalog() {
        catalog.getItems().forEach(System.out::println);
    }

    private void showCatalogStats() {
        System.out.println("Общо обекти: " + catalog.getTotalItems());
        System.out.println("Общо време: " + catalog.getTotalDurationFormatted());
    }

    private void saveCatalog() {
        try {
            JsonFileManager.saveCatalog(catalog.getItems(), "catalog.json");
            System.out.println("Каталогът е записан в catalog.json");
        } catch (Exception e) {
            System.out.println("Грешка при запис: " + e.getMessage());
        }
    }

    private void loadCatalog() {
        try {
            List<AudioItem> items = JsonFileManager.loadCatalog("catalog.json");
            catalog.clear();
            catalog.addAll(items);
            System.out.println("Каталогът е зареден от catalog.json");
        } catch (Exception e) {
            System.out.println("Грешка при зареждане: " + e.getMessage());
        }
    }

    // ================= ПЛЕЙЛИСТ =================
    private void createPlaylist() {
        System.out.print("Име на нов плейлист: ");
        String name = scanner.nextLine();
        if (playlists.containsKey(name)) {
            System.out.println("Плейлист с това име вече съществува!");
        } else {
            playlists.put(name, new Playlist(name));
            System.out.println("Плейлист '" + name + "' е създаден.");
        }
    }

    private Playlist selectPlaylist() {
        if (playlists.isEmpty()) {
            System.out.println("Няма създадени плейлисти.");
            return null;
        }
        System.out.println("Налични плейлисти:");
        playlists.keySet().forEach(System.out::println);
        System.out.print("Избери плейлист: ");
        String name = scanner.nextLine();
        return playlists.get(name);
    }

    private void addItemToPlaylist() {
        Playlist playlist = selectPlaylist();
        if (playlist == null) return;

        System.out.print("Заглавие на обекта за добавяне: ");
        String title = scanner.nextLine();
        AudioItem item = catalog.searchByTitle(title);
        if (item != null) {
            Command cmd = new AddItemToPlaylistCommand(playlist, item);
            try {
                cmd.execute();
                undoStack.push(cmd);
                redoStack.clear();
                System.out.println("Добавен обект '" + title + "' в плейлист '" + playlist.getName() + "'");
            } catch (Exception e) {
                System.out.println("Грешка: " + e.getMessage());
            }
        } else System.out.println("Не е намерен обект с това заглавие.");
    }

    private void removeItemFromPlaylist() {
        Playlist playlist = selectPlaylist();
        if (playlist == null) return;

        System.out.print("Заглавие на обекта за триене: ");
        String title = scanner.nextLine();
        AudioItem item = playlist.searchByTitle(title);
        if (item != null) {
            Command cmd = new RemoveItemFromPlaylistCommand(playlist, item);
            try {
                cmd.execute();
                undoStack.push(cmd);
                redoStack.clear();
                System.out.println("Обектът '" + title + "' е премахнат от плейлист '" + playlist.getName() + "'");
            } catch (Exception e) {
                System.out.println("Грешка: " + e.getMessage());
            }
        } else System.out.println("Обектът не е намерен в плейлиста.");
    }

    private void sortPlaylist() {
        Playlist playlist = selectPlaylist();
        if (playlist != null) {
            playlist.sortByTitle();
            System.out.println("Плейлист '" + playlist.getName() + "' е сортиран по заглавие.");
        }
    }

    private void showPlaylist() {
        Playlist playlist = selectPlaylist();
        if (playlist != null) {
            System.out.println("Съдържание на плейлист '" + playlist.getName() + "':");
            playlist.getItems().forEach(System.out::println);
        }
    }

    private void savePlaylist() {
        Playlist playlist = selectPlaylist();
        if (playlist != null) {
            try {
                JsonFileManager.savePlaylist(playlist, playlist.getName() + ".json");
                System.out.println("Плейлистът е записан в " + playlist.getName() + ".json");
            } catch (Exception e) {
                System.out.println("Грешка при запис: " + e.getMessage());
            }
        }
    }

    private void loadPlaylist() {
        System.out.print("Име на плейлист за зареждане: ");
        String name = scanner.nextLine();
        try {
            Playlist playlist = JsonFileManager.loadPlaylist(name + ".json", name);
            playlists.put(name, playlist);
            System.out.println("Плейлистът '" + name + "' е зареден.");
        } catch (Exception e) {
            System.out.println("Грешка при зареждане: " + e.getMessage());
        }
    }

    // ================= Undo / Redo =================
    private void undo() {
        if (!undoStack.isEmpty()) {
            Command cmd = undoStack.pop();
            try {
                cmd.undo();
                redoStack.push(cmd);
                System.out.println("Undo извършен.");
            } catch (Exception e) {
                System.out.println("Грешка при Undo: " + e.getMessage());
            }
        } else System.out.println("Няма какво да отменим.");
    }

    private void redo() {
        if (!redoStack.isEmpty()) {
            Command cmd = redoStack.pop();
            try {
                cmd.execute();
                undoStack.push(cmd);
                System.out.println("Redo извършен.");
            } catch (Exception e) {
                System.out.println("Грешка при Redo: " + e.getMessage());
            }
        } else System.out.println("Няма какво да възстановим.");
    }
}
