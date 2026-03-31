import library.service.LibraryService;
import library.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        String dataDir = "data";
        LibraryService service = new LibraryService(dataDir);
        ConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }
}
