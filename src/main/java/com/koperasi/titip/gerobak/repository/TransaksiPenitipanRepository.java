package com.koperasi.titip.gerobak.repository;

import com.koperasi.titip.gerobak.entity.TransaksiPenitipan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransaksiPenitipanRepository extends JpaRepository<TransaksiPenitipan, Long> {

    @Query("SELECT t FROM TransaksiPenitipan t WHERE YEAR(t.tanggalMulaiTitip) = :year AND MONTH(t.tanggalMulaiTitip) = :month")
    List<TransaksiPenitipan> findByMonthAndYear(@Param("month") int month, @Param("year") int year);

    @Query("SELECT COUNT(t) FROM TransaksiPenitipan t WHERE t.status = 'AKTIF'")
    Integer countActiveTransactions();

    @Query("SELECT COALESCE(SUM(t.totalBiaya), 0) FROM TransaksiPenitipan t WHERE t.tanggalMulaiTitip BETWEEN :start AND :end")
    BigDecimal sumPendapatanByPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countByStatus(TransaksiPenitipan.StatusTransaksi status);

    // 1. Validasi: Cari transaksi aktif untuk sebuah gerobak yang bentrok dengan rentang tanggal baru
    @Query("SELECT t FROM TransaksiPenitipan t WHERE t.gerobak.id = :gerobakId AND t.status = 'AKTIF' AND (:tanggalAkhir > t.tanggalMulaiTitip AND :tanggalMulai < t.tanggalAkhirTitip)")
    List<TransaksiPenitipan> findOverlappingTransactions(
            @Param("gerobakId") Long gerobakId,
            @Param("tanggalMulai") LocalDate tanggalMulai,
            @Param("tanggalAkhir") LocalDate tanggalAkhir);

    // 2. Validasi: Hitung jumlah transaksi aktif di suatu lokasi pada rentang waktu tertentu
    @Query("SELECT COUNT(t) FROM TransaksiPenitipan t WHERE t.lokasiPenitipan.id = :lokasiId AND t.status = 'AKTIF' AND (:tanggalAkhir > t.tanggalMulaiTitip AND :tanggalMulai < t.tanggalAkhirTitip)")
    Integer countActiveTransactionsInLocation(
            @Param("lokasiId") Long lokasiId,
            @Param("tanggalMulai") LocalDate tanggalMulai,
            @Param("tanggalAkhir") LocalDate tanggalAkhir);

    // 3. Mencari transaksi berdasarkan ID Pedagang
    List<TransaksiPenitipan> findByPedagangId(Long pedagangId);

    // 4. Mencari transaksi dengan status tertentu
    List<TransaksiPenitipan> findByStatus(TransaksiPenitipan.StatusTransaksi status);
}