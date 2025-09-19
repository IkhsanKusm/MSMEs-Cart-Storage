package com.koperasi.titip.gerobak.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
@Table(name = "pembayaran")
public class Pembayaran {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relasi One-to-One: Satu pembayaran untuk satu transaksi
    // @JoinColumn ditempatkan di sisi yang "owning" the relationship (yang menyimpan foreign key)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaksi_id", nullable = false, unique = true)
    @JsonIgnore
    private TransaksiPenitipan transaksiPenitipan;

    public enum MetodePembayaran {
        TUNAI, TRANSFER, QRIS
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodePembayaran metodePembayaran;

    public enum StatusPembayaran {
        PENDING, LUNAS, GAGAL
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPembayaran statusPembayaran = StatusPembayaran.PENDING;

    private LocalDateTime waktuPembayaran; // Akan diisi saat status berubah menjadi LUNAS

    // Logika untuk menandai pembayaran lunas dan mengisi timestamp
    public void setStatusPembayaran(StatusPembayaran status) {
        this.statusPembayaran = status;
        if (status == StatusPembayaran.LUNAS) {
            this.waktuPembayaran = LocalDateTime.now();
        }
    }
}