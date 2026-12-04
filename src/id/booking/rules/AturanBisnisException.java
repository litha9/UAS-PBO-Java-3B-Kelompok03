package id.booking.rules;

/** Dilempar ketika operasi melanggar aturan bisnis SRS (pesannya aman ditampilkan ke admin). */
public class AturanBisnisException extends RuntimeException {
    public AturanBisnisException(String message) {
        super(message);
    }
}
