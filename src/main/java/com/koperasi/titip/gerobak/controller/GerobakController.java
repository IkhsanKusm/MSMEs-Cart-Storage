package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.entity.Gerobak;
import com.koperasi.titip.gerobak.service.GerobakService;
import com.koperasi.titip.gerobak.service.PedagangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/gerobak")
public class GerobakController {

    @Autowired
    private GerobakService gerobakService;

    // Membutuhkan PedagangService untuk validasi
    @Autowired
    private PedagangService pedagangService;

    // GET /api/gerobak -> Ambil semua gerobak
    @GetMapping
    public ResponseEntity<List<Gerobak>> getAllGerobak() {
        List<Gerobak> semuaGerobak = gerobakService.findAll();
        return new ResponseEntity<>(semuaGerobak, HttpStatus.OK);
    }

    // GET /api/gerobak/{id} -> Ambil 1 gerobak by ID
    @GetMapping("/{id}")
    public ResponseEntity<Gerobak> getGerobakById(@PathVariable("id") Long id) {
        Optional<Gerobak> gerobak = gerobakService.findById(id);
        return gerobak.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // GET /api/gerobak/pedagang/{pedagangId} -> Ambil semua gerobak milik seorang pedagang
    @GetMapping("/pedagang/{pedagangId}")
    public ResponseEntity<List<Gerobak>> getGerobakByPedagangId(@PathVariable("pedagangId") Long pedagangId) {
        List<Gerobak> gerobakPedagang = gerobakService.findByPedagangId(pedagangId);
        return new ResponseEntity<>(gerobakPedagang, HttpStatus.OK);
    }

    // POST /api/gerobak -> Buat gerobak baru
    // Perhatikan: RequestBody harus menyertakan ID pedagang, bukan objek pedagang lengkap
    @PostMapping
    public ResponseEntity<Gerobak> createGerobak(@RequestBody Gerobak gerobak) {
        try {
            // Validasi: Pastikan pedagang dengan ID tersebut ada di database
            if (gerobak.getPedagang() == null || gerobak.getPedagang().getId() == null) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST); // HTTP 400: ID pedagang wajib diisi
            }
            // Cek apakah pedagang exists
            Long pedagangId = gerobak.getPedagang().getId();
            var pedagangExists = pedagangService.findById(pedagangId);
            if (pedagangExists.isEmpty()) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST); // HTTP 400: Pedagang tidak ditemukan
            }
            // Jika validasi lolos, simpan gerobak
            Gerobak gerobakBaru = gerobakService.save(gerobak);
            return new ResponseEntity<>(gerobakBaru, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // PUT /api/gerobak/{id} -> Update gerobak
    @PutMapping("/{id}")
    public ResponseEntity<Gerobak> updateGerobak(@PathVariable("id") Long id, @RequestBody Gerobak gerobakData) {
        Optional<Gerobak> gerobakOptional = gerobakService.findById(id);

        if (gerobakOptional.isPresent()) {
            Gerobak _gerobak = gerobakOptional.get(); // Data lama dari database

            // Update field-field yang boleh diubah
            _gerobak.setNama(gerobakData.getNama());
            _gerobak.setUkuran(gerobakData.getUkuran());
            // NOTE: Mengubah pemilik gerobak (pedagang) melalui update mungkin bukan ide baik.
            // Jika ingin fitur pindah pemilik, butuh validasi dan logika tambahan.

            Gerobak updatedGerobak = gerobakService.save(_gerobak);
            return new ResponseEntity<>(updatedGerobak, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // DELETE /api/gerobak/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteGerobak(@PathVariable("id") Long id) {
        try {
            gerobakService.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}