package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.entity.Pedagang;
import com.koperasi.titip.gerobak.service.PedagangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pedagang") // Base URL untuk semua endpoint di controller ini
public class PedagangController {

    @Autowired
    private PedagangService pedagangService;

    // GET /api/pedagang -> Ambil semua data pedagang
    @GetMapping
    public ResponseEntity<List<Pedagang>> getAllPedagang() {
        List<Pedagang> semuaPedagang = pedagangService.findAll();
        return new ResponseEntity<>(semuaPedagang, HttpStatus.OK); // HTTP 200 OK
    }

    // GET /api/pedagang/{id} -> Ambil data 1 pedagang berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<Pedagang> getPedagangById(@PathVariable("id") Long id) {
        Optional<Pedagang> pedagang = pedagangService.findById(id);
        // Jika ditemukan, kembalikan data dan status OK
        // Jika tidak ditemukan, kembalikan status NOT_FOUND (404)
        return pedagang.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST /api/pedagang -> Buat data pedagang baru
    @PostMapping
    public ResponseEntity<Pedagang> createPedagang(@RequestBody Pedagang pedagang) {
        try {
            Pedagang pedagangBaru = pedagangService.save(pedagang);
            return new ResponseEntity<>(pedagangBaru, HttpStatus.CREATED); // HTTP 201 CREATED
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR); // HTTP 500
        }
    }

    // PUT /api/pedagang/{id} -> Update data pedagang yang sudah ada
    @PutMapping("/{id}")
    public ResponseEntity<Pedagang> updatePedagang(@PathVariable("id") Long id, @RequestBody Pedagang pedagangData) {
        Optional<Pedagang> pedagangOptional = pedagangService.findById(id);

        if (pedagangOptional.isPresent()) {
            Pedagang _pedagang = pedagangOptional.get(); // Data lama dari database
            _pedagang.setNama(pedagangData.getNama());
            _pedagang.setAlamat(pedagangData.getAlamat());
            _pedagang.setNomorTelepon(pedagangData.getNomorTelepon());

            Pedagang updatedPedagang = pedagangService.save(_pedagang);
            return new ResponseEntity<>(updatedPedagang, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // DELETE /api/pedagang/{id} -> Hapus data pedagang
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deletePedagang(@PathVariable("id") Long id) {
        try {
            pedagangService.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // HTTP 204 NO CONTENT
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}