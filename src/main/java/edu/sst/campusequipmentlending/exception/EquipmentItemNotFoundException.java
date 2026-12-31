package edu.sst.campusequipmentlending.exception;

public class EquipmentItemNotFoundException extends RuntimeException {
    public EquipmentItemNotFoundException(long id) {
        super("Equipment item " + id + " was not found");
    }
}
