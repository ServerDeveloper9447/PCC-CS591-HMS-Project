package hospital.exceptions;

public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String messege) {
        super(messege);
    }
}