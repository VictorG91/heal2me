package com.heal2me.heal2me.entities;

/** Valores de la columna status. Son constantes, y no un enum, porque se guardan en minúsculas. */
public final class AppointmentStatus {

    public static final String PENDING = "pending";
    public static final String CONFIRMED = "confirmed";
    public static final String CANCELED = "canceled";
    public static final String COMPLETED = "completed";

    private AppointmentStatus() {
    }
}
