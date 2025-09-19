package com.koperasi.titip.gerobak.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "gerobak")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "pedagang", "transaksiAktif"})
public class Gerobak {
    public enum UkuranGerobak {
        KECIL, BESAR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nama;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UkuranGerobak ukuran;

    // Relasi Many-to-One: Banyak gerobak dimiliki oleh satu pedagang
    // @JoinColumn untuk menamakan foreign key column di tabel 'gerobak'
    @ManyToOne(fetch = FetchType.LAZY) // FetchType.LAZY untuk optimasi performance
    @JoinColumn(name = "pedagang_id", nullable = false)
    @JsonIgnoreProperties("daftarGerobak")
    private Pedagang pedagang;

    // Relasi One-to-One: Satu gerobak bisa memiliki satu transaksi aktif
    @OneToOne(mappedBy = "gerobak")
    @JsonIgnoreProperties("gerobak")
    private TransaksiPenitipan transaksiAktif;

    // MANUAL GETTERS AND SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public UkuranGerobak getUkuran() {
        return ukuran;
    }

    public void setUkuran(UkuranGerobak ukuran) {
        this.ukuran = ukuran;
    }

    public Pedagang getPedagang() {
        return pedagang;
    }

    public void setPedagang(Pedagang pedagang) {
        this.pedagang = pedagang;
    }

    public TransaksiPenitipan getTransaksiAktif() {
        return transaksiAktif;
    }

    public void setTransaksiAktif(TransaksiPenitipan transaksiAktif) {
        this.transaksiAktif = transaksiAktif;
    }

}