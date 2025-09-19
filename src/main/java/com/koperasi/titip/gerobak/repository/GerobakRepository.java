package com.koperasi.titip.gerobak.repository;

import com.koperasi.titip.gerobak.entity.Gerobak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GerobakRepository extends JpaRepository<Gerobak, Long> {
    // Mencari semua gerobak milik seorang pedagang berdasarkan ID pedagang
    List<Gerobak> findByPedagangId(Long pedagangId);

    // Mencari gerobak berdasarkan nama (opsional, untuk fitur search)
    List<Gerobak> findByNamaContainingIgnoreCase(String nama);

}