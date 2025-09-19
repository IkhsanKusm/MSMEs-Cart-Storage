package com.koperasi.titip.gerobak.dto;

import com.koperasi.titip.gerobak.entity.Pembayaran;

public class PembayaranRequestDTO {
    private Pembayaran.MetodePembayaran metodePembayaran;
    private Pembayaran.StatusPembayaran statusPembayaran;
    private Long transaksiPenitipanId; // Hanya butuh ID, bukan objek lengkap

    // GETTERS dan SETTERS
    public Pembayaran.MetodePembayaran getMetodePembayaran() { return metodePembayaran; }
    public void setMetodePembayaran(Pembayaran.MetodePembayaran metodePembayaran) { this.metodePembayaran = metodePembayaran; }

    public Pembayaran.StatusPembayaran getStatusPembayaran() { return statusPembayaran; }
    public void setStatusPembayaran(Pembayaran.StatusPembayaran statusPembayaran) { this.statusPembayaran = statusPembayaran; }

    public Long getTransaksiPenitipanId() { return transaksiPenitipanId; }
    public void setTransaksiPenitipanId(Long transaksiPenitipanId) { this.transaksiPenitipanId = transaksiPenitipanId; }
}