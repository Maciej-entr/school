package org.example;

import java.util.Scanner;

/**
 * CLI interface for the packing simulator.
 * Handles user input, simulation flow, and statistics display.
 */
public class App {
    // Maksymalne wymiary paczek (ograniczenia symulacji)
    private static final double MAX_WIDTH = 2.0;
    private static final double MAX_HEIGHT = 3.0;
    private static final double MAX_DEPTH = 5.0;

    private final Scanner scanner;  // Do pobierania danych od użytkownika
    private final PackingSimulator simulator;

    public App() {
        this.scanner = new Scanner(System.in);
        this.simulator = new PackingSimulator();
    }

  public static void main(String[] args) {
    App app = new App();
    try {
        app.start();    // Uruchom główną pętlę
    } catch (Exception e) {
        System.err.println("Error: " + e.getMessage());
        e.printStackTrace();
    } finally {
        app.scanner.close();    // Zamknij Scanner po zakończeniu
    }
}

     /**
     * Główna pętla uruchamiajaca menu programu.
     */

    public void start() {
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getChoiceBetween(1, 3); // Odczyt wyboru użytkownika
            switch (choice) {
                case 1 -> runSimulationFlow();
                case 2 -> showDetailedStatistics();
                case 3 -> running = false;
            }
        }
        System.out.println("Dziekujemy za uzycie symulatora paczek!");
    }

     /**
     * Wyświetla menu główne.
     */

    private void displayMenu() {
        System.out.println("""
            \n=== Menu symulatora paczek ===
            1. Przeprowadz nowa symulacje
            2. Wyswietl szczegolowe statystyki
            3. Wyjdz
            Wybierz (1-3):""");
    }

     /**
     * Obsługuje proces dodawania paczek do symulacji.
     */

    private void runSimulationFlow() {
        System.out.print("Wprowadz dla ilu paczek chcesz przeprowadzic symulacje: ");
        int packageCount = getPositiveInt();

        simulator.reset(); // Reset poprzedniego stanu

        for (int i = 0; i < packageCount; i++) {
            System.out.printf("\nWprowadz wartosci dla paczki %d:%n", i + 1);
            double width = getDimension("Szerokosc:", MAX_WIDTH);
            double height = getDimension("Wysokosc:", MAX_HEIGHT);
            double depth = getDimension("Glebokosc", MAX_DEPTH);
            simulator.addPackage(new Package("PKG-" + (i + 1), width, height, depth));
        }

        simulator.runSimulation();   // Rozpocznij symulację
        simulator.printStatistics();    // Wyświetl statystyki
    }

     /**
     * Pokazuje szczegółowe statystyki kontenerów i paczek.
     */

    private void showDetailedStatistics() {
        if (simulator.getContainers().isEmpty()) {
            System.out.println("Brak danych symulacji. Najpierw przeprowadz symulacje.");
            return;
        }

        System.out.println("\n=== Dokladne Statysktyki Kontenerow ===");
        simulator.getContainers().forEach(container -> {
            System.out.printf(
                "Kontener %s (%.2fm x %.2fm x %.2fm, %.2f%% w uzyciu):%n",
                container.getId(),
                container.getWidth(),
                container.getHeight(),
                container.getDepth(),
                container.getUtilization()
            );
            container.getPackages().forEach(pkg -> System.out.printf(
                "  - %s (%.2fm x %.2fm x %.2fm, Obj: %.2fm^3)%n",
                pkg.getId(), pkg.getWidth(), pkg.getHeight(), pkg.getDepth(), pkg.getVolume()
            ));
        });
    }

    // ====== Pomocnicze metody walidacyjne ======

    private int getChoiceBetween(int min, int max) {
        while (true) {
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                if (choice >= min && choice <= max) {
                    scanner.nextLine();
                    return choice;
                }
            } else {
                scanner.next(); // Odrzuć błędny input
            }
            System.out.printf("Prosze podaj liczbe pomiedzy %d a %d: ", min, max);
        }
    }

    private int getPositiveInt() {
        while (true) {
            if (scanner.hasNextInt()) {
                int val = scanner.nextInt();
                if (val > 0) {
                    scanner.nextLine();
                    return val;
                }
            } else {
                scanner.next();
            }
            System.out.print("Podaj liczbe dodatnia: ");
        }
    }

    private double getDimension(String name, double max) {
        while (true) {
            System.out.printf("%s (max %.2fm): ", name, max);
            if (scanner.hasNextDouble()) {
                double val = scanner.nextDouble();
                if (val > 0 && val <= max) {
                    scanner.nextLine(); // Consume newline
                    return val;
                }
                System.out.printf("%s musi byc pomiedzy 0 a %.2f.%n", name, max);
            } else {
                scanner.next(); // Discard invalid input
                System.out.println("Prosze wprowadz wlasciwy numer.");
            }
        }
    }
}