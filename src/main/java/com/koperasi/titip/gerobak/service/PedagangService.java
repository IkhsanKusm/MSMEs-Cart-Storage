package com.koperasi.titip.gerobak.service;

import com.koperasi.titip.gerobak.entity.Pedagang;
import com.koperasi.titip.gerobak.repository.PedagangRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PedagangService {

    @Autowired
    private PedagangRepository pedagangRepository;

    @Autowired
    private GerobakService gerobakService;

    // CREATE & UPDATE
    public Pedagang save(Pedagang pedagang) {
        return pedagangRepository.save(pedagang);
    }

    // READ ALL
    public List<Pedagang> findAll() {
        return pedagangRepository.findAll();
    }

    // READ BY ID
    public Optional<Pedagang> findById(Long id) {
        return pedagangRepository.findById(id);
    }

    // DELETE
    public void deleteById(Long id) {
        pedagangRepository.deleteById(id);
    }

    // SEARCH BY NAME
    public List<Pedagang> findByNama(String nama) {
        return pedagangRepository.findByNamaContainingIgnoreCase(nama);
    }

    public long count() {
        return pedagangRepository.count();
    }
}