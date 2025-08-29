package br.com.dio.exception;

public class UseNotFoundException extends RuntimeException {

    public UseNotFoundException(final String message){
        super(message);
    }

}
