package org.example;

public class OrderNumberGenerator {

    public static String generateOrderNumber(OrderRequest zamowienie) {
        Customer klient = zamowienie.getCustomer();

        // Pobieramy imie
        String imie = klient.getFirstName();
        
        // Pobieramy nazwisko
        String nazwisko = klient.getLastName();

        // Pobieramy email
        String email = klient.getEmail();

        // Pierwsza litera imienia
        String pierwszaLiteraImienia = imie.length() > 0 ? imie.substring(0, 1) : "";
        
        // Trzecia litera z emaila
        String trzeciaLiteraEmaila = email.length() >= 3 ? email.substring(2, 3) : "";

        // Łączenie kodów produktów z danymi dla każdego produktu
        StringBuilder kodyProdukow = new StringBuilder();
        for (OrderItem item : zamowienie.getOrderItems()) {
            kodyProdukow.append(pierwszaLiteraImienia)
                       .append(nazwisko)
                       .append(trzeciaLiteraEmaila)
                       .append(item.getQuantity())
                       .append(item.getUnit())
                       .append(item.getProductCode());
        }

        return kodyProdukow.toString();
    }
}