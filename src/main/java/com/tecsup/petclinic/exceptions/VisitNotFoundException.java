package com.tecsup.petclinic.exceptions;

public class VisitNotFoundException extends Exception {
    public static final long serialVersionUID = 1L;
    public VisitNotFoundException(String message) {
        super(message);
    }
}
