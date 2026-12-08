package hospital.exceptions;

public class DuplicateRecordException extends RuntimeException {
    public DuplicateRecordException(String messege) {
        super(messege);
    }
}