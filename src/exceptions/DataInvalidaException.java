package src.exceptions;

public class DataInvalidaException extends Exception {
    public DataInvalidaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

