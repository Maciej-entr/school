package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JsonFileLoader {
    private ObjectMapper mapper;

    public JsonFileLoader() {
        this.mapper = new ObjectMapper();
    }

    public List<OrderRequest> loadOrderRequests(String directoryPath) {
        List<OrderRequest> zamowienia = new ArrayList<>();
        File katalog = new File(directoryPath);

        if (!katalog.exists()) {
            System.err.println("Katalog nie istnieje: " + directoryPath);
            return zamowienia;
        }

        if (!katalog.isDirectory()) {
            System.err.println("Ścieżka nie jest katalogiem: " + directoryPath);
            return zamowienia;
        }

        File[] pliki = katalog.listFiles((dir, name) -> name.endsWith(".json"));

        if (pliki != null && pliki.length > 0) {
            for (File plik : pliki) {
                try {
                    OrderRequest zamowienie = mapper.readValue(plik, OrderRequest.class);
                    zamowienia.add(zamowienie);
                } catch (IOException e) {
                    System.err.println("Błąd wczytywania: " + plik.getName() + " - " + e.getMessage());
                }
            }
        } else {
            System.out.println("Nie znaleziono plików JSON w katalogu: " + directoryPath);
        }

        return zamowienia;
    }

    public List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        String[] fileNames = {"customer.json", "customer-2.json", "customer-3.json", "customer-4.json"};

        for (String fileName : fileNames) {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
                if (is != null) {
                    String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    Customer customer = new ObjectMapper().readValue(json, Customer.class);
                    customers.add(customer);
                    System.out.println("Załadowano: " + fileName);
                } else {
                    System.out.println("Nie znaleziono: " + fileName);
                }
            } catch (Exception e) {
                System.err.println("Błąd wczytywania " + fileName + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
        return customers;
    }
}
