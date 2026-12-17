package application;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {
    private final BookingDao dao = new BookingDao();
    private final TextField customerId = new TextField();
    private final TextField name = new TextField();
    private final TextField phone = new TextField();
    private final TextField plate = new TextField();
    private final TextField model = new TextField();
    private final ComboBox<String> service = new ComboBox<>();
    private final DatePicker date = new DatePicker();
    private final ComboBox<String> time = new ComboBox<>();
    private final GridPane form = new GridPane();
    private final TableView<Booking> table = new TableView<>();
    private final Button book = new Button("Book Service");
    private final Button view = new Button("View Bookings");
    private final Label status = new Label("Choose View Bookings to load saved appointments.");

    @Override
    public void start(Stage stage) {
        String title = "Vehicle Service Booking System";
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: #173655;");
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: #f3f6fa; -fx-font-size: 13px;");
        root.setTop(heading);

        service.getItems().addAll("Oil Change", "Tire Service", "Brake Inspection", "General Maintenance");
        service.setPromptText("Choose a service");
        date.setEditable(false);
        date.setPromptText("Choose a date");
        time.setPromptText("Choose a time");
        for (int hour = 8; hour <= 17; hour++) {
            time.getItems().addAll(String.format(java.util.Locale.ROOT, "%02d:00", hour),
                                   String.format(java.util.Locale.ROOT, "%02d:30", hour));
        }
        phone.setPromptText("416-555-0101");
        plate.setPromptText("ABCD 123");
        model.setPromptText("Toyota Corolla");
        form.setHgap(14);
        form.setVgap(12);
        form.setPadding(new Insets(18));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
        field(0, 0, "Customer ID", customerId);
        field(0, 1, "Customer Name", name);
        field(0, 2, "Phone Number", phone);
        field(0, 3, "Service Type", service);
        field(2, 0, "Vehicle Registration Number", plate);
        field(2, 1, "Vehicle Make and Model", model);
        field(2, 2, "Appointment Date", date);
        field(2, 3, "Appointment Time", time);

        book.setStyle("-fx-background-color: #15589a; -fx-text-fill: white; -fx-font-weight: bold;");
        book.setPadding(new Insets(8, 16, 8, 16));
        HBox actions = new HBox(12, book, view);
        actions.setAlignment(Pos.CENTER_RIGHT);
        column("ID", 55, b -> String.valueOf(b.id()));
        column("Customer ID", 105, Booking::customerId);
        column("Name", 130, Booking::name);
        column("Phone", 130, Booking::phone);
        column("Plate", 105, Booking::plate);
        column("Vehicle", 150, Booking::model);
        column("Service", 165, Booking::service);
        column("Date", 110, b -> b.date().toString());
        column("Time", 70, Booking::time);
        table.setPlaceholder(new Label("No bookings displayed."));
        VBox content = new VBox(14, form, actions, table);
        content.setPadding(new Insets(18, 0, 14, 0));
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setCenter(content);
        status.setWrapText(true);
        root.setBottom(status);

        book.setOnAction(e -> save());
        view.setOnAction(e -> background(dao::findAll, rows -> {
            table.getItems().setAll(rows);
            message("Loaded " + rows.size() + " booking(s).", false);
        }));
        stage.setTitle(title);
        stage.setScene(new Scene(root, 1100, 645));
        stage.setMinWidth(870);
        stage.setMinHeight(510);
        stage.show();
    }

    private void field(int col, int row, String label, Control input) {
        Label caption = new Label(label);
        caption.setLabelFor(input);
        input.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(input, Priority.ALWAYS);
        form.add(caption, col, row);
        form.add(input, col + 1, row);
    }

    private void column(String title, int width, Function<Booking, String> value) {
        TableColumn<Booking, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(col);
    }

    private void save() {
        // Read controls on the FX thread before handing the data to the worker.
        Booking b = new Booking(0, customerId.getText().strip(), name.getText().strip(),
                phone.getText().strip(), plate.getText().strip(), model.getText().strip(),
                service.getValue(), date.getValue(), time.getValue());
        try {
            b.validate();
        } catch (IllegalArgumentException ex) {
            message(ex.getMessage(), true);
            return;
        }
        background(() -> {
            dao.insert(b);
            return b;
        }, saved -> message("Booked for " + saved.name() + " on " + saved.date()
                + " at " + saved.time() + ". Click View Bookings to refresh.", false));
    }

    private <T> void background(Callable<T> operation, Consumer<T> success) {
        busy(true);
        status.setStyle("");
        status.setText("Processing...");
        BookingRunnable<T> worker = new BookingRunnable<>(operation, result -> {
            busy(false);
            success.accept(result);
        }, error -> {
            busy(false);
            message(error, true);
        });
        new Thread(worker, "booking-jdbc").start();
    }

    private void busy(boolean active) {
        form.setDisable(active);
        book.setDisable(active);
        view.setDisable(active);
    }

    private void message(String text, boolean error) {
        status.setText(text);
        status.setStyle(error ? "-fx-text-fill: #af2235;" : "-fx-text-fill: #126449;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
