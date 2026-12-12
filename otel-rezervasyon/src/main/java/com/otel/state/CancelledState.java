package com.otel.state;

/** Son durum: iptal edilen rezervasyon odayı meşgul etmez. */
public class CancelledState extends ReservationState {

    @Override public String getCode() { return "CANCELLED"; }
    @Override public String getDisplayName() { return "İptal Edildi"; }

    @Override
    public boolean blocksRoom() { return false; }
}
