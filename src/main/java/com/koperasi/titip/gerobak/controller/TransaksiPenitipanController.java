package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.dto.TransaksiRequestDTO;
import com.koperasi.titip.gerobak.entity.TransaksiPenitipan;
import com.koperasi.titip.gerobak.service.TransaksiPenitipanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/transaksi")
public class TransaksiPenitipanController {

    private static final Logger logger = LoggerFactory.getLogger(TransaksiPenitipanController.class);

    @Autowired
    private TransaksiPenitipanService transaksiPenitipanService;

    // GET /api/transaksi
    @GetMapping
    public ResponseEntity<List<TransaksiPenitipan>> getAllTransaksi() {
        List<TransaksiPenitipan> semuaTransaksi = transaksiPenitipanService.findAll();
        return new ResponseEntity<>(semuaTransaksi, HttpStatus.OK);
    }

    // GET /api/transaksi/aktif
    @GetMapping("/aktif")
    public ResponseEntity<List<TransaksiPenitipan>> getTransaksiAktif() {
        List<TransaksiPenitipan> transaksiAktif = transaksiPenitipanService.findActiveTransactions();
        return new ResponseEntity<>(transaksiAktif, HttpStatus.OK);
    }

    // GET /api/transaksi/pedagang/{pedagangId}
    @GetMapping("/pedagang/{pedagangId}")
    public ResponseEntity<List<TransaksiPenitipan>> getTransaksiByPedagangId(@PathVariable("pedagangId") Long pedagangId) {
        List<TransaksiPenitipan> transaksiPedagang = transaksiPenitipanService.findByPedagangId(pedagangId);
        return new ResponseEntity<>(transaksiPedagang, HttpStatus.OK);
    }

    // GET /api/transaksi/{id}
    @GetMapping("/{id}")
    public ResponseEntity<TransaksiPenitipan> getTransaksiById(@PathVariable("id") Long id) {
        Optional<TransaksiPenitipan> transaksi = transaksiPenitipanService.findById(id);
        return transaksi.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST /api/transaksi -> Buat transaksi baru (PENTING: Ini endpoint inti)
    @PostMapping
    public ResponseEntity<?> createTransaksi(@RequestBody TransaksiPenitipan transaksi) {
        try {
            // Gunakan service yang sudah berisi validasi bisnis
            TransaksiPenitipan transaksiBaru = transaksiPenitipanService.createTransaksi(transaksi);
            return new ResponseEntity<>(transaksiBaru, HttpStatus.CREATED);
        } catch (Exception e) {
            // Tangkap exception yang dilempar oleh service dan kirimkan pesan errornya
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/dto")
    public ResponseEntity<?> createTransaksiWithDTO(@RequestBody TransaksiRequestDTO transaksiRequest) {
        logger.info("Received DTO request: {}", transaksiRequest);
        try {
            // Panggil service method yang baru yang menerima DTO
            TransaksiPenitipan transaksiBaru = transaksiPenitipanService.createTransaksiFromDTO(transaksiRequest);
            logger.info("Transaction created successfully with ID: {}", transaksiBaru.getId());
            return new ResponseEntity<>(transaksiBaru, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Error creating transaction from DTO: ", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // PUT /api/transaksi/{id} -> Update transaksi (Hati-hati, bisa mempengaruhi logika bisnis)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransaksi(@PathVariable("id") Long id, @RequestBody TransaksiPenitipan transaksiData) {
        try {
            transaksiData.setId(id); // Pastikan ID yang di-update sesuai dengan path
            TransaksiPenitipan updatedTransaksi = transaksiPenitipanService.updateTransaksi(transaksiData);
            return new ResponseEntity<>(updatedTransaksi, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // PATCH /api/transaksi/{id}/batalkan -> Batalkan transaksi
    @PatchMapping("/{id}/batalkan")
    public ResponseEntity<?> batalkanTransaksi(@PathVariable("id") Long id) {
        try {
            TransaksiPenitipan transaksiDibatalkan = transaksiPenitipanService.batalkanTransaksi(id);
            return new ResponseEntity<>(transaksiDibatalkan, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // DELETE /api/transaksi/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteTransaksi(@PathVariable("id") Long id) {
        try {
            transaksiPenitipanService.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}