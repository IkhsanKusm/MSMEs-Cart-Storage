package com.koperasi.titip.gerobak.service;

import com.koperasi.titip.gerobak.entity.LokasiPenitipan;
import com.koperasi.titip.gerobak.repository.LokasiPenitipanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class LokasiPenitipanService {

    @Autowired
    private LokasiPenitipanRepository lokasiPenitipanRepository;

    // CREATE & UPDATE
    public LokasiPenitipan save(LokasiPenitipan lokasiPenitipan) {
        return lokasiPenitipanRepository.save(lokasiPenitipan);
    }

    // READ ALL
    public List<LokasiPenitipan> findAll() {
        return lokasiPenitipanRepository.findAll();
    }

    // READ BY ID
    public Optional<LokasiPenitipan> findById(Long id) {
        return lokasiPenitipanRepository.findById(id);
    }

    // DELETE
    public void deleteById(Long id) {
        lokasiPenitipanRepository.deleteById(id);
    }

    // SEARCH BY NAME
    public List<LokasiPenitipan> findByNama(String nama) {
        return lokasiPenitipanRepository.findByNamaContainingIgnoreCase(nama);
    }
}