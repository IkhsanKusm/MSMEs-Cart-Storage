package com.koperasi.titip.gerobak.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "lokasi_penitipan")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "daftarTransaksi"})
public class LokasiPenitipan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nama;

    private String alamat;

    @Column(nullable = false)
    private Integer kapasitasMaksimal;

    private String jamOperasional;

    @OneToMany(mappedBy = "lokasiPenitipan")
    @JsonIgnoreProperties("lokasiPenitipan")
    private List<TransaksiPenitipan> daftarTransaksi = new ArrayList<>();
}
