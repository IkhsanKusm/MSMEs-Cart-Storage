package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.entity.Pembayaran;
import com.koperasi.titip.gerobak.service.PembayaranService;
import com.koperasi.titip.gerobak.dto.PembayaranRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pembayaran")
public class PembayaranController {

    @Autowired
    private PembayaranService pembayaranService;

    // GET /api/pembayaran/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Pembayaran> getPembayaranById(@PathVariable("id") Long id) {
        Optional<Pembayaran> pembayaran = pembayaranService.findById(id);
        return pembayaran.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // GET /api/pembayaran/transaksi/{transaksiId} -> Cari pembayaran berdasarkan ID transaksi
    @GetMapping("/transaksi/{transaksiId}")
    public ResponseEntity<Pembayaran> getPembayaranByTransaksiId(@PathVariable("transaksiId") Long transaksiId) {
        Optional<Pembayaran> pembayaran = pembayaranService.findByTransaksiId(transaksiId);
        return pembayaran.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST /api/pembayaran/dto -> Catat pembayaran baru dengan DTO
    @PostMapping("/dto")
    public ResponseEntity<?> createPembayaranWithDTO(@RequestBody PembayaranRequestDTO pembayaranRequest) {
        try {
            Pembayaran pembayaranBaru = pembayaranService.createPembayaranFromDTO(pembayaranRequest);
            return new ResponseEntity<>(pembayaranBaru, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // POST /api/pembayaran -> Catat pembayaran baru
    //@PostMapping
    //public ResponseEntity<?> createPembayaran(@RequestBody Pembayaran pembayaran) {
    //    try {
    //        Pembayaran pembayaranBaru = pembayaranService.createPembayaran(pembayaran);
    //        return new ResponseEntity<>(pembayaranBaru, HttpStatus.CREATED);
    //    } catch (Exception e) {
    //        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    //    }
    //}

    // PATCH /api/pembayaran/{id}/konfirmasi -> Konfirmasi pembayaran lunas
    @PatchMapping("/{id}/konfirmasi")
    public ResponseEntity<?> konfirmasiPembayaran(@PathVariable("id") Long id) {
        try {
            Pembayaran pembayaranLunas = pembayaranService.konfirmasiPembayaranLunas(id);
            return new ResponseEntity<>(pembayaranLunas, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // PUT /api/pembayaran/{id} -> Update data pembayaran
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePembayaran(@PathVariable("id") Long id, @RequestBody Pembayaran pembayaranData) {
        try {
            pembayaranData.setId(id); // Pastikan ID yang di-update sesuai
            Pembayaran updatedPembayaran = pembayaranService.updatePembayaran(pembayaranData);
            return new ResponseEntity<>(updatedPembayaran, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // DELETE /api/pembayaran/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deletePembayaran(@PathVariable("id") Long id) {
        try {
            pembayaranService.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}