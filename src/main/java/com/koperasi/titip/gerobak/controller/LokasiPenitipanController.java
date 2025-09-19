package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.entity.LokasiPenitipan;
import com.koperasi.titip.gerobak.service.LokasiPenitipanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lokasi_penitipan") // Base URL untuk semua endpoint di controller ini
public class LokasiPenitipanController {

    @Autowired
    private LokasiPenitipanService lokasiPenitipanService;

    // GET /api/lokasi_penitipan -> Ambil semua data lokasi penitipan
    @GetMapping
    public ResponseEntity<List<LokasiPenitipan>> getAllLokasiPenitipan() {
        List<LokasiPenitipan> semuaLokasiPenitipan = lokasiPenitipanService.findAll();
        return new ResponseEntity<>(semuaLokasiPenitipan, HttpStatus.OK); // HTTP 200 OK
    }

    // GET /api/lokasi_penitipan/{id} -> Ambil data 1 lokasi penitipan berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<LokasiPenitipan> getLokasiPenitipanById(@PathVariable("id") Long id) {
        Optional<LokasiPenitipan> lokasiPenitipan = lokasiPenitipanService.findById(id);
        // Jika ditemukan, kembalikan data dan status OK
        // Jika tidak ditemukan, kembalikan status NOT_FOUND (404)
        return lokasiPenitipan.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST /api/lokasi_penitipan -> Buat data lokasi penitipan baru
    @PostMapping
    public ResponseEntity<LokasiPenitipan> createLokasiPenitipan(@RequestBody LokasiPenitipan lokasiPenitipan) {
        try {
            LokasiPenitipan lokasiPenitipanBaru = lokasiPenitipanService.save(lokasiPenitipan);
            return new ResponseEntity<>(lokasiPenitipanBaru, HttpStatus.CREATED); // HTTP 201 CREATED
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // HTTP 500
        }
    }

    // PUT /api/lokasi_penitipan/{id} -> Update data lokasi penitipan yang sudah ada
    @PutMapping("/{id}")
    public ResponseEntity<LokasiPenitipan> updateLokasiPenitipan(@PathVariable("id") Long id, @RequestBody LokasiPenitipan lokasiPenitipanData) {
        Optional<LokasiPenitipan> lokasiOptional = lokasiPenitipanService.findById(id);

        if (lokasiOptional.isPresent()) {
            LokasiPenitipan _lokasiPenitipan = lokasiOptional.get(); // Data lama dari database

            // HANYA update field-field yang dimiliki LokasiPenitipan
            _lokasiPenitipan.setNama(lokasiPenitipanData.getNama());
            _lokasiPenitipan.setAlamat(lokasiPenitipanData.getAlamat());
            _lokasiPenitipan.setKapasitasMaksimal(lokasiPenitipanData.getKapasitasMaksimal());
            _lokasiPenitipan.setJamOperasional(lokasiPenitipanData.getJamOperasional());
            // HAPUS baris yang mencoba update nomorTelepon, karena field itu tidak ada

            LokasiPenitipan updatedLokasi = lokasiPenitipanService.save(_lokasiPenitipan);
            return new ResponseEntity<>(updatedLokasi, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // DELETE /api/lokasi_penitipan/{id} -> Hapus data lokasi_penitipan
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deletePedagang(@PathVariable("id") Long id) {
        try {
            lokasiPenitipanService.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // HTTP 204 NO CONTENT
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}