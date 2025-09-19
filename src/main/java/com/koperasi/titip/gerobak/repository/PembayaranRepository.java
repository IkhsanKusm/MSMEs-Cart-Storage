package com.koperasi.titip.gerobak.repository;

import com.koperasi.titip.gerobak.entity.Pembayaran;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PembayaranRepository extends JpaRepository<Pembayaran, Long> {
    // Mencari pembayaran berdasarkan ID transaksi
    Optional<Pembayaran> findByTransaksiPenitipanId(Long transaksiId);
}