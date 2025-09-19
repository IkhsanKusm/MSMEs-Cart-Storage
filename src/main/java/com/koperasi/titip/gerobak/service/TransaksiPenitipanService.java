package com.koperasi.titip.gerobak.service;

import com.koperasi.titip.gerobak.dto.TransaksiRequestDTO;
import com.koperasi.titip.gerobak.entity.Gerobak;
import com.koperasi.titip.gerobak.entity.LokasiPenitipan;
import com.koperasi.titip.gerobak.entity.Pedagang;
import com.koperasi.titip.gerobak.entity.TransaksiPenitipan;
import com.koperasi.titip.gerobak.repository.TransaksiPenitipanRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransaksiPenitipanService {

    @Autowired
    private TransaksiPenitipanRepository transaksiPenitipanRepository;
    @Autowired
    private LokasiPenitipanService lokasiPenitipanService;
    @Autowired
    private GerobakService gerobakService;
    @Autowired
    private PedagangService pedagangService;

    // CREATE - dengan validasi bisnis
    @Transactional // Penting agar operasi database ini atomic (all or nothing)
    public TransaksiPenitipan createTransaksi(TransaksiPenitipan transaksiFromRequest) {

        // 1. AMBIL DATA LENGKAP dari database berdasarkan ID yang dikirim client
        // Ambil dan set LokasiPenitipan yang lengkap
        LokasiPenitipan lokasiLengkap = lokasiPenitipanService.findById(transaksiFromRequest.getLokasiPenitipan().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lokasi Penitipan tidak ditemukan."));
        transaksiFromRequest.setLokasiPenitipan(lokasiLengkap); // Ganti dengan objek yang lengkap

        // Ambil dan set Gerobak yang lengkap
        Gerobak gerobakLengkap = gerobakService.findById(transaksiFromRequest.getGerobak().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gerobak tidak ditemukan."));
        transaksiFromRequest.setGerobak(gerobakLengkap);

        // Ambil dan set Pedagang yang lengkap (opsional, tapi baik untuk konsistensi)
        Pedagang pedagangLengkap = pedagangService.findById(transaksiFromRequest.getPedagang().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedagang tidak ditemukan."));
        transaksiFromRequest.setPedagang(pedagangLengkap);

        // 2. Validasi: Gerobak tidak boleh double booking (gunakan ID dari objek yang sudah lengkap)
        List<TransaksiPenitipan> transaksiBentrok = transaksiPenitipanRepository.findOverlappingTransactions(
                transaksiFromRequest.getGerobak().getId(),
                transaksiFromRequest.getTanggalMulaiTitip(),
                transaksiFromRequest.getTanggalAkhirTitip()
        );
        if (!transaksiBentrok.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gerobak sudah memiliki transaksi aktif pada tanggal yang dimaksud.");
        }

        // 3. Validasi: Kapasitas lokasi penitipan (gunakan kapasitas dari objek yang sudah lengkap)
        Integer jumlahTransaksiAktif = transaksiPenitipanRepository.countActiveTransactionsInLocation(
                transaksiFromRequest.getLokasiPenitipan().getId(),
                transaksiFromRequest.getTanggalMulaiTitip(),
                transaksiFromRequest.getTanggalAkhirTitip()
        );
        // Mendapatkan kapasitas maksimal lokasi dari objek yang lengkap
        Integer kapasitasMaksimal = transaksiFromRequest.getLokasiPenitipan().getKapasitasMaksimal(); // <- Sekarang tidak NULL

        if (jumlahTransaksiAktif >= kapasitasMaksimal) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lokasi penitipan sudah penuh pada tanggal yang dimaksud.");
        }

        // 4. Set status awal
        transaksiFromRequest.setStatus(TransaksiPenitipan.StatusTransaksi.AKTIF);

        // 5. Biaya akan otomatis dihitung oleh @PrePersist di Entity
        return transaksiPenitipanRepository.save(transaksiFromRequest);
    }

    public List<TransaksiPenitipan> getLaporanBulanan(int month, int year) {
        return transaksiPenitipanRepository.findByMonthAndYear(month, year);
    }

    public Integer getJumlahGerobakAktif() {
        return transaksiPenitipanRepository.countActiveTransactions();
    }

    // READ ALL
    public List<TransaksiPenitipan> findAll() {
        return transaksiPenitipanRepository.findAll();
    }

    // READ BY ID
    public Optional<TransaksiPenitipan> findById(Long id) {
        return transaksiPenitipanRepository.findById(id);
    }

    // READ BY PEDAGANG ID
    public List<TransaksiPenitipan> findByPedagangId(Long pedagangId) {
        return transaksiPenitipanRepository.findByPedagangId(pedagangId);
    }

    // UPDATE - Hanya untuk update data tertentu, bukan untuk pembayaran
    public TransaksiPenitipan updateTransaksi(TransaksiPenitipan transaksi) {
        // Validasi sederhana: pastikan transaksi exist
        if (!transaksiPenitipanRepository.existsById(transaksi.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaksi tidak ditemukan.");
        }
        // @PreUpdate di entity akan otomatis menghitung ulang biaya jika tanggal berubah
        return transaksiPenitipanRepository.save(transaksi);
    }

    // DELETE
    public void deleteById(Long id) {
        transaksiPenitipanRepository.deleteById(id);
    }

    // BUSINESS LOGIC: Membatalkan transaksi
    @Transactional
    public TransaksiPenitipan batalkanTransaksi(Long id) {
        TransaksiPenitipan transaksi = transaksiPenitipanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaksi tidak ditemukan."));

        // Hanya transaksi aktif yang bisa dibatalkan
        if (transaksi.getStatus() != TransaksiPenitipan.StatusTransaksi.AKTIF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hanya transaksi aktif yang dapat dibatalkan.");
        }

        transaksi.setStatus(TransaksiPenitipan.StatusTransaksi.DIBATALKAN);
        return transaksiPenitipanRepository.save(transaksi);
    }

    // BUSINESS LOGIC: Mengambil data transaksi aktif
    public List<TransaksiPenitipan> findActiveTransactions() {
        return transaksiPenitipanRepository.findByStatus(TransaksiPenitipan.StatusTransaksi.AKTIF);
    }

    @Transactional
    public TransaksiPenitipan createTransaksiFromDTO(TransaksiRequestDTO dto) {

        // 1. AMBIL DATA LENGKAP dari database berdasarkan ID dari DTO
        LokasiPenitipan lokasiLengkap = lokasiPenitipanService.findById(dto.getLokasiPenitipanId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lokasi Penitipan tidak ditemukan."));

        Gerobak gerobakLengkap = gerobakService.findById(dto.getGerobakId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gerobak tidak ditemukan."));

        Pedagang pedagangLengkap = pedagangService.findById(dto.getPedagangId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedagang tidak ditemukan."));

        // 2. BUAT ENTITY dari data DTO
        TransaksiPenitipan transaksi = new TransaksiPenitipan();
        transaksi.setTanggalMulaiTitip(dto.getTanggalMulaiTitip());
        transaksi.setTanggalAkhirTitip(dto.getTanggalAkhirTitip());
        transaksi.setLokasiPenitipan(lokasiLengkap);
        transaksi.setGerobak(gerobakLengkap);
        transaksi.setPedagang(pedagangLengkap);
        transaksi.setStatus(TransaksiPenitipan.StatusTransaksi.AKTIF);

        // 3. Validasi: Gerobak tidak boleh double booking
        List<TransaksiPenitipan> transaksiBentrok = transaksiPenitipanRepository.findOverlappingTransactions(
                dto.getGerobakId(),
                dto.getTanggalMulaiTitip(),
                dto.getTanggalAkhirTitip()
        );
        if (!transaksiBentrok.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gerobak sudah memiliki transaksi aktif pada tanggal yang dimaksud.");
        }

        // 4. Validasi: Kapasitas lokasi penitipan
        Integer jumlahTransaksiAktif = transaksiPenitipanRepository.countActiveTransactionsInLocation(
                dto.getLokasiPenitipanId(),
                dto.getTanggalMulaiTitip(),
                dto.getTanggalAkhirTitip()
        );
        Integer kapasitasMaksimal = lokasiLengkap.getKapasitasMaksimal();

        if (jumlahTransaksiAktif >= kapasitasMaksimal) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lokasi penitipan sudah penuh pada tanggal yang dimaksud.");
        }

        // 5. Simpan. @PrePersist akan otomatis menghitung totalBiaya
        return transaksiPenitipanRepository.save(transaksi);
    }

    public BigDecimal getTotalPendapatanBulanIni() {
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());

        return transaksiPenitipanRepository.sumPendapatanByPeriod(startOfMonth, endOfMonth);
    }

    public long countActiveTransactions() {
        return transaksiPenitipanRepository.countByStatus(TransaksiPenitipan.StatusTransaksi.AKTIF);
    }
}