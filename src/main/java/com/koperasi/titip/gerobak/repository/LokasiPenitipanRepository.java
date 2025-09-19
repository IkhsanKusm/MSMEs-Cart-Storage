package com.koperasi.titip.gerobak.repository;

import com.koperasi.titip.gerobak.entity.LokasiPenitipan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LokasiPenitipanRepository extends JpaRepository<LokasiPenitipan, Long> {
    // Tambahkan baris ini untuk mendukung pencarian di Service
    List<LokasiPenitipan> findByNamaContainingIgnoreCase(String nama);
}