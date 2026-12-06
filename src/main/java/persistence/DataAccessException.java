package persistence;

/** Unchecked wrapper for {@link java.sql.SQLException}s raised by the JDBC repositories. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
