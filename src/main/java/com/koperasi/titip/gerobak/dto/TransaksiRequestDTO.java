package com.koperasi.titip.gerobak.dto;

import java.time.LocalDate;

public class TransaksiRequestDTO {
    private LocalDate tanggalMulaiTitip;
    private LocalDate tanggalAkhirTitip;
    private Long pedagangId;
    private Long gerobakId;
    private Long lokasiPenitipanId;

    // GETTERS dan SETTERS
    public LocalDate getTanggalMulaiTitip() { return tanggalMulaiTitip; }
    public void setTanggalMulaiTitip(LocalDate tanggalMulaiTitip) { this.tanggalMulaiTitip = tanggalMulaiTitip; }

    public LocalDate getTanggalAkhirTitip() { return tanggalAkhirTitip; }
    public void setTanggalAkhirTitip(LocalDate tanggalAkhirTitip) { this.tanggalAkhirTitip = tanggalAkhirTitip; }

    public Long getPedagangId() { return pedagangId; }
    public void setPedagangId(Long pedagangId) { this.pedagangId = pedagangId; }

    public Long getGerobakId() { return gerobakId; }
    public void setGerobakId(Long gerobakId) { this.gerobakId = gerobakId; }

    public Long getLokasiPenitipanId() { return lokasiPenitipanId; }
    public void setLokasiPenitipanId(Long lokasiPenitipanId) { this.lokasiPenitipanId = lokasiPenitipanId; }
}