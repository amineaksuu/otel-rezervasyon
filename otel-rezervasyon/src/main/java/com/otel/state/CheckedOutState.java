package com.otel.state;

/** Son durum: hiçbir geçişe izin verilmez. Geçmiş konaklamalar bu durumdaki rezervasyonlardır. */
public class CheckedOutState extends ReservationState {

    @Override public String getCode() { return "CHECKED_OUT"; }
    @Override public String getDisplayName() { return "Tamamlandı"; }

    @Override
    public boolean blocksRoom() { return false; }
}
