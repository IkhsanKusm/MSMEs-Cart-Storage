package com.koperasi.titip.gerobak.repository;

import com.koperasi.titip.gerobak.entity.Pedagang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedagangRepository extends JpaRepository<Pedagang, Long> {
    // Query Method: Spring Data JPA otomatis membuat query dari nama method ini.
    // Ini akan mencari pedagang yang 'nama'-nya mengandung string tertentu (case insensitive)
    List<Pedagang> findByNamaContainingIgnoreCase(String nama);

}