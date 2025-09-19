package com.koperasi.titip.gerobak.service;

import com.koperasi.titip.gerobak.entity.Gerobak;
import com.koperasi.titip.gerobak.repository.GerobakRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class GerobakService {

    @Autowired
    private GerobakRepository gerobakRepository;

    // CREATE & UPDATE
    public Gerobak save(Gerobak gerobak) {
        return gerobakRepository.save(gerobak);
    }

    // READ ALL
    public List<Gerobak> findAll() {
        return gerobakRepository.findAll();
    }

    // READ BY ID
    public Optional<Gerobak> findById(Long id) {
        return gerobakRepository.findById(id);
    }

    // DELETE
    public void deleteById(Long id) {
        gerobakRepository.deleteById(id);
    }

    // NEW: Mencari gerobak berdasarkan ID Pedagang
    public List<Gerobak> findByPedagangId(Long pedagangId) {
        return gerobakRepository.findByPedagangId(pedagangId);
    }

    public List<Gerobak> findByNamaContainingIgnoreCase(String nama) {
        return gerobakRepository.findByNamaContainingIgnoreCase(nama);
    }

    public long count() {
        return gerobakRepository.count();
    }
}