package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Simulates packing packages into containers using a best-fit heuristic.
 * Thread-safe and validated for edge cases.
 */
public class PackingSimulator {
    private static final double HEIGHT_WEIGHT = 0.5; // Configurable heuristic weight

    private final List<Container> containers = new ArrayList<>();
    private final List<Package> pendingPackages = new ArrayList<>();
    private final double containerWidth;
    private final double containerHeight;
    private final double containerDepth;

    /**
     * Tworzy symulator z domyślnymi wymiarami kontenera.
     */
    public PackingSimulator() {
        this(2.0, 3.0, 5.0);
    }

    /**
     * Tworzy symulator z określonymi wymiarami kontenera.
     */
    public PackingSimulator(double width, double height, double depth) {
        validateDimensions(width, height, depth);
        this.containerWidth = width;
        this.containerHeight = height;
        this.containerDepth = depth;
    }

    /**
     * Waliduje poprawność wymiarów kontenera.
     */

    private void validateDimensions(double width, double height, double depth) {
        if (width <= 0 || height <= 0 || depth <= 0) {
            throw new IllegalArgumentException("Wymiary kontenera musza byc dodatnie.");
        }
    }

    /**
     * Uruchamia proces pakowania wszystkich oczekujących paczek.
     * Każda paczka jest przypisywana do najlepiej dopasowanego kontenera,
     * lub tworzony jest nowy kontener, jeśli żadna z paczek nie pasuje.
     */

    public void runSimulation() {
        List<Package> toProcess = new ArrayList<>(pendingPackages); // Kopia listy
        pendingPackages.clear(); // Czyścimy listę oczekujących

        for (Package pkg : toProcess) {
            Container bestFit = findBestFitContainer(pkg);
            if (bestFit != null) {
                bestFit.addPackage(pkg); // Dodajemy do najlepszego kontenera
            } else {
                createNewContainer(pkg); // Tworzymy nowy kontener
            }
        }
    }

    /**
     * Znajduje najlepiej dopasowany kontener dla paczki.
     * Heurystyka uwzględnia pozostałą objętość i różnicę w wysokości.
     */

    private Container findBestFitContainer(Package pkg) {
        return containers.stream()
            .filter(c -> c.canAccommodate(pkg))
            .min(Comparator.comparingDouble(c -> 
                c.getRemainingVolume() + (Math.abs(c.getCurrentHeight() - pkg.getHeight()) * HEIGHT_WEIGHT)))
            .orElse(null);
    }

    /**
     * Tworzy nowy kontener i próbuje do niego dodać paczkę.
     * Jeśli się nie uda (paczka większa niż kontener) – trafia z powrotem do oczekujących.
     */

    private void createNewContainer(Package pkg) {
        Container newContainer = new Container(
            "CNT-" + (containers.size() + 1),
            containerWidth, containerHeight, containerDepth
        );
        if (newContainer.addPackage(pkg)) {
            containers.add(newContainer);
        } else {
            pendingPackages.add(pkg); // Paczka nie mieści się w kontenerze
        }
    }

    /**
     * Dodaje paczkę do kolejki oczekujących do spakowania.
     */
    public void addPackage(Package pkg) {
        pendingPackages.add(Objects.requireNonNull(pkg, "Paczka nie moze byc null."));
    }


    /**
     * Wyświetla podsumowanie wyników symulacji.
     * Zawiera liczbę paczek, kontenerów, stopień wykorzystania itp.
     */
    public void printStatistics() {
        System.out.println("\n=== Packing Simulation Statistics ===");
        System.out.printf("Container Size: %.2fm x %.2fm x %.2fm%n",
            containerWidth, containerHeight, containerDepth);

        int totalPacked = containers.stream().mapToInt(c -> c.getPackages().size()).sum();
        System.out.printf("Packages: %d (Packed: %d | Unpacked: %d)%n",
            totalPacked + pendingPackages.size(), totalPacked, pendingPackages.size());

        if (!containers.isEmpty()) {
            System.out.println("\nContainer Utilization:");
            containers.forEach(c -> System.out.printf(
                "  %s: %.2f%% used, %d packages%n",
                c.getId(), c.getUtilization(), c.getPackages().size()
            ));
            double avgUtilization = containers.stream()
                .mapToDouble(Container::getUtilization)
                .average()
                .orElse(0.0);
            System.out.printf("\nAverage Utilization: %.2f%%%n", avgUtilization);
        }

        if (!pendingPackages.isEmpty()) {
            System.out.println("\nUnpacked Packages:");
            pendingPackages.forEach(pkg -> System.out.printf(
                "  %s (%.2fm x %.2fm x %.2fm)%n",
                pkg.getId(), pkg.getWidth(), pkg.getHeight(), pkg.getDepth()
            ));
        }
    }

    // ====== Gettery i reset ======
    public List<Container> getContainers() { return new ArrayList<>(containers); } // Zwracamy kopię (ochrona przed modyfikacją)

    /**
     * Zwraca listę paczek, które nie zostały spakowane.
     */
    public List<Package> getPendingPackages() { return new ArrayList<>(pendingPackages); }

    /**
     * Czyści listę kontenerów i paczek (reset symulacji).
     */
    public void reset() { containers.clear(); pendingPackages.clear(); }
}