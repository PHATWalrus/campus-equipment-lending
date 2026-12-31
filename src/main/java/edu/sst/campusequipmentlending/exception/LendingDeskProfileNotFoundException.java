package edu.sst.campusequipmentlending.exception;

public class LendingDeskProfileNotFoundException extends RuntimeException {
    public LendingDeskProfileNotFoundException(long id) {
        super("Lending desk profile " + id + " was not found");
    }
}
