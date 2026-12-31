package edu.sst.campusequipmentlending.exception;

public class DuplicateLendingDeskProfileEmailException extends RuntimeException {
    public DuplicateLendingDeskProfileEmailException() {
        super("This contact email is already in use");
    }
}
