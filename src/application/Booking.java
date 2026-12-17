package application;

import java.time.LocalDate;

public record Booking(int id, String customerId, String name, String phone,
                      String plate, String model, String service, LocalDate date, String time) {
    public void validate() {
        for (String field : new String[]{customerId, name, phone, plate, model, service, time}) {
            if (field == null || field.isBlank())
                throw new IllegalArgumentException("Complete all fields and select a service and time.");
        }
        if (customerId.length() > 20 || name.length() > 100 || model.length() > 100)
            throw new IllegalArgumentException("Use up to 20 characters for ID and 100 for name or model.");

        String digits = phone.replaceAll("\\D", "");
        if (phone.length() > 20 || !phone.matches("\\+?[0-9 .()-]+")
                || digits.length() < 7 || digits.length() > 15
                || !phone.matches("[^()]*+(\\([0-9]{1,5}\\)[^()]*)?"))
            throw new IllegalArgumentException("Enter a valid phone number, e.g. 416-555-0101.");

        if (!plate.matches("(?i)(?=.{2,20}$)[a-z0-9]+([ -][a-z0-9]+)*"))
            throw new IllegalArgumentException("Use 2-20 letters or digits with optional spaces or hyphens for the plate.");
        if (date == null || date.isBefore(LocalDate.now()) || date.getYear() > 9999)
            throw new IllegalArgumentException("Choose today or a later date.");
        if (!time.matches("([01][0-9]|2[0-3]):[0-5][0-9]"))
            throw new IllegalArgumentException("Choose a valid appointment time.");
    }
}
