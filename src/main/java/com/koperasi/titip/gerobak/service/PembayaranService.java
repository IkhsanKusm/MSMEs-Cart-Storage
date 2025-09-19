package com.koperasi.titip.gerobak.service;

import com.koperasi.titip.gerobak.entity.Pembayaran;
import com.koperasi.titip.gerobak.entity.TransaksiPenitipan;
import com.koperasi.titip.gerobak.repository.PembayaranRepository;
import com.koperasi.titip.gerobak.dto.PembayaranRequestDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Optional;

@Service
public class PembayaranService {

    @Autowired
    private PembayaranRepository pembayaranRepository;

    @Autowired
    private TransaksiPenitipanService transaksiPenitipanService;

    @Transactional
    public Pembayaran createPembayaranFromDTO(PembayaranRequestDTO dto) {
        try {
        // Validasi: Pastikan transaksi exist
        TransaksiPenitipan transaksi = transaksiPenitipanService.findById(dto.getTransaksiPenitipanId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaksi tidak ditemukan."));

            // Validasi: Cek apakah sudah ada pembayaran untuk transaksi ini
            Optional<Pembayaran> existingPembayaran = pembayaranRepository.findByTransaksiPenitipanId(dto.getTransaksiPenitipanId());
            if (existingPembayaran.isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transaksi ini sudah memiliki pembayaran.");
            }

        // Buat objek Pembayaran dari DTO
        Pembayaran pembayaran = new Pembayaran();
        pembayaran.setMetodePembayaran(dto.getMetodePembayaran());
        pembayaran.setStatusPembayaran(dto.getStatusPembayaran());
        pembayaran.setTransaksiPenitipan(transaksi); // Set objek transaksi yang lengkap

        // Jika status langsung LUNAS, panggil method setStatus agar timestamp terisi
        if (pembayaran.getStatusPembayaran() == Pembayaran.StatusPembayaran.LUNAS) {
            pembayaran.setStatusPembayaran(Pembayaran.StatusPembayaran.LUNAS);
        }

        return pembayaranRepository.save(pembayaran);
    } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transaksi ini sudah memiliki pembayaran.");
        }
    }

    // CREATE - Mencatat pembayaran baru
    @Transactional
    public Pembayaran createPembayaran(Pembayaran pembayaranFromRequest) {
        // Validasi: Pastikan transaksi exist
        TransaksiPenitipan transaksi = transaksiPenitipanService.findById(pembayaranFromRequest.getTransaksiPenitipan().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaksi tidak ditemukan."));

        // Set transaksi yang lengkap ke pembayaran
        pembayaranFromRequest.setTransaksiPenitipan(transaksi);

        // Jika status langsung LUNAS, panggil method setStatus agar timestamp terisi
        if (pembayaranFromRequest.getStatusPembayaran() == Pembayaran.StatusPembayaran.LUNAS) {
            pembayaranFromRequest.setStatusPembayaran(Pembayaran.StatusPembayaran.LUNAS);
        }

        return pembayaranRepository.save(pembayaranFromRequest);
    }

    // READ BY ID
    public Optional<Pembayaran> findById(Long id) {
        return pembayaranRepository.findById(id);
    }

    // READ BY TRANSACTION ID
    public Optional<Pembayaran> findByTransaksiId(Long transaksiId) {
        return pembayaranRepository.findByTransaksiPenitipanId(transaksiId);
    }

    // BUSINESS LOGIC: Konfirmasi Pembayaran (Update Status to LUNAS)
    @Transactional
    public Pembayaran konfirmasiPembayaranLunas(Long id) {
        Pembayaran pembayaran = pembayaranRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Data pembayaran tidak ditemukan."));

        // Ubah status menjadi LUNAS (method setStatus akan otomatis set waktuPembayaran)
        pembayaran.setStatusPembayaran(Pembayaran.StatusPembayaran.LUNAS);

        return pembayaranRepository.save(pembayaran);
    }

    // UPDATE - Untuk update data pembayaran lainnya (misalnya metode)
    public Pembayaran updatePembayaran(Pembayaran pembayaran) {
        // Validasi: pastikan pembayaran exist
        if (!pembayaranRepository.existsById(pembayaran.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Data pembayaran tidak ditemukan.");
        }
        return pembayaranRepository.save(pembayaran);
    }

    // DELETE
    public void deleteById(Long id) {
        pembayaranRepository.deleteById(id);
    }
}