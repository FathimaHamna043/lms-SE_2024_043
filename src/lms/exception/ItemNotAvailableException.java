package lms.exception;

// Checked: the caller can recover, for example by choosing another item.
public class ItemNotAvailableException extends Exception {
    public ItemNotAvailableException(String message) {
        super(message);
    }
}