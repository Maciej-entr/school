package org.example;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== System Przetwarzania Zamówień ===\n");

        // Wczytanie pliku appsettings.properties
        AppConfig config = new AppConfig();
        String katalogZamowien = config.getOrdersRequestDirectory();
        
        if (katalogZamowien == null) {
            System.err.println("Nie można kontynuować - brak konfiguracji katalogu zamówień.");
            System.exit(1);
            return;
        }

        // Wczytanie plików
        JsonFileLoader loader = new JsonFileLoader();
        List<OrderRequest> zamowienia = loader.loadOrderRequests(katalogZamowien);

        // Przetwarzanie zamówień
        for (int i = 0; i < zamowienia.size(); i++) {
            OrderRequest zamowienie = zamowienia.get(i);

            System.out.println("=== Zamówienie #" + (i + 1) + " ===");

            // Generowanie numeru zamówienia
            String numerZamowienia = OrderNumberGenerator.generateOrderNumber(zamowienie);
            System.out.println("Numer zamówienia: " + numerZamowienia);

            // Dane klienta
            Customer klient = zamowienie.getCustomer();
            System.out.println("\nKlient:");
            System.out.println("  " + klient.getFirstName() + " " + klient.getLastName());
            System.out.println("  Email: " + klient.getEmail());
            System.out.println("  Telefon: " + klient.getPhoneNumber());

            // Pozycje zamówienia
            System.out.println("\nProdukty:");
            for (int j = 0; j < zamowienie.getOrderItems().size(); j++) {
                OrderItem item = zamowienie.getOrderItems().get(j);
                System.out.println("  " + (j + 1) + ". " + item.getProductCode() +
                        " - " + item.getQuantity() + " " + item.getUnit());
            }

            System.out.println();
        }

        System.out.println("Zakończono przetwarzanie " + zamowienia.size() + " zamówień.");
    }
}