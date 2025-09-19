package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.entity.TransaksiPenitipan;
import com.koperasi.titip.gerobak.service.GerobakService;
import com.koperasi.titip.gerobak.service.PedagangService;
import com.koperasi.titip.gerobak.service.TransaksiPenitipanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    @Autowired
    private TransaksiPenitipanService transaksiService;
    private PedagangService pedagangService;
    private GerobakService gerobakService;

    // Laporan pendapatan bulanan
    @GetMapping("/bulanan/{year}/{month}")
    public ResponseEntity<List<TransaksiPenitipan>> getLaporanBulanan(@PathVariable int year, @PathVariable int month) {
        List<TransaksiPenitipan> laporan = transaksiService.getLaporanBulanan(month, year);
        return new ResponseEntity<>(laporan, HttpStatus.OK);
    }

    // Jumlah gerobak aktif
    @GetMapping("/gerobak-aktif")
    public ResponseEntity<Integer> getJumlahGerobakAktif() {
        Integer count = transaksiService.getJumlahGerobakAktif();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPedagang", pedagangService.count());
        stats.put("totalGerobak", gerobakService.count());
        stats.put("totalTransaksiAktif", transaksiService.countActiveTransactions());
        stats.put("totalPendapatanBulanIni", transaksiService.getTotalPendapatanBulanIni());

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/pedagang/stats")
    public ResponseEntity<Map<String, Object>> getPedagangStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPedagang", pedagangService.count());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/gerobak/stats")
    public ResponseEntity<Map<String, Object>> getGerobakStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalGerobak", gerobakService.count());
        return ResponseEntity.ok(stats);
    }
}