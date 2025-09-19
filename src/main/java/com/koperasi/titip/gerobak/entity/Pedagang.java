package com.koperasi.titip.gerobak.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "pedagang")
public class Pedagang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nama;

    private String nomorTelepon;
    private String alamat;

    // Relasi One-to-Many: Satu pedagang bisa punya banyak gerobak
    // mappedBy = "pedagang" mengacu pada field 'pedagang' di entity Gerobak
    // cascade = CascadeType.ALL agar operasi (hapus, update) pada Pedagang juga berlaku untuk Gerobaknya
    // orphanRemoval = true jika sebuah Gerobak dihapus dari daftar, ia akan dihapus dari database
    @OneToMany(mappedBy = "pedagang", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // Memutus loop serialisasi
    private List<Gerobak> daftarGerobak = new ArrayList<>();

    // Relasi One-to-Many: Satu pedagang bisa punya banyak transaksi
    @OneToMany(mappedBy = "pedagang")
    @JsonManagedReference // Memutus loop serialisasi
    private List<TransaksiPenitipan> daftarTransaksi = new ArrayList<>();

}