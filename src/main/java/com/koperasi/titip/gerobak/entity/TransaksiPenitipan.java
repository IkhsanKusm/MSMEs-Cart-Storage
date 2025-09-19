package com.koperasi.titip.gerobak.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
@Table(name = "transaksi_penitipan")
public class TransaksiPenitipan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relasi Many-to-One: Banyak transaksi dimiliki oleh satu pedagang
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedagang_id", nullable = false)
    @JsonIgnore
    private Pedagang pedagang;

    // Relasi Many-to-One: Banyak transaksi untuk satu gerobak
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gerobak_id", nullable = false)
    @JsonIgnore
    private Gerobak gerobak;

    // Relasi Many-to-One: Banyak transaksi di satu lokasi
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lokasi_id", nullable = false)
    @JsonIgnore
    private LokasiPenitipan lokasiPenitipan;

    @Column(nullable = false)
    private LocalDate tanggalMulaiTitip;

    @Column(nullable = false)
    private LocalDate tanggalAkhirTitip;

    // Biaya akan dihitung otomatis sebelum disimpan (lihat @PrePersist)
    private BigDecimal totalBiaya;

    public enum StatusTransaksi {
        AKTIF, SELESAI, DIBATALKAN
    }

    @Enumerated(EnumType.STRING)
    private StatusTransaksi status = StatusTransaksi.AKTIF;

    // Relasi One-to-One: Satu transaksi memiliki satu entri pembayaran
    @OneToOne(mappedBy = "transaksiPenitipan", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Pembayaran pembayaran;

    // --- LOGIKA BISNIS ---

    // Method untuk menghitung jumlah bulan penitipan (pembulatan ke atas)
    public long getJumlahBulan() {
        long daysBetween = ChronoUnit.DAYS.between(tanggalMulaiTitip, tanggalAkhirTitip);
        // Pembulatan ke atas: jika titipan 32 hari, dianggap 2 bulan (32/30 = 1.07 -> ceil -> 2)
        double months = (double) daysBetween / 30;
        return (long) Math.ceil(months);
    }

    // Method untuk menghitung biaya berdasarkan ukuran gerobak dan lama titip
    public BigDecimal hitungTotalBiaya() {
        long jumlahBulan = getJumlahBulan();
        BigDecimal hargaPerBulan;

        if (gerobak.getUkuran() == Gerobak.UkuranGerobak.KECIL) {
            hargaPerBulan = new BigDecimal("200000");
        } else {
            hargaPerBulan = new BigDecimal("300000");
        }
        return hargaPerBulan.multiply(new BigDecimal(jumlahBulan));
    }

    // Annotation @PrePersist: Method ini akan otomatis dijalankan
    // tepat SEBELUM entity ini disimpan untuk pertama kalinya ke database.
    @PrePersist
    public void onPrePersist() {
        this.totalBiaya = hitungTotalBiaya();
    }

    // Annotation @PreUpdate: Method ini akan otomatis dijalankan
    // tepat SEBELUM entity ini di-update di database.
    @PreUpdate
    public void onPreUpdate() {
        this.totalBiaya = hitungTotalBiaya();
    }
}