package application;

import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.application.Platform;

public class BookingRunnable<T> implements Runnable {
    private final Callable<T> operation;
    private final Consumer<T> success;
    private final Consumer<String> failure;

    public BookingRunnable(Callable<T> operation, Consumer<T> success, Consumer<String> failure) {
        this.operation = operation;
        this.success = success;
        this.failure = failure;
    }

    @Override
    public void run() {
        try {
            T result = operation.call();
            Platform.runLater(() -> success.accept(result));
        } catch (SQLException ex) {
            String message = "28000".equals(ex.getSQLState())
                ? "Check VEHICLE_DB_PASSWORD and the MySQL user in Eclipse."
                : "Database error. Check MySQL, Connector/J and database.sql. View bookings before retrying.";
            Platform.runLater(() -> failure.accept(message));
        } catch (Exception ex) {
            Platform.runLater(() -> failure.accept("Unexpected error. Check the data and reload bookings."));
        }
    }
}
