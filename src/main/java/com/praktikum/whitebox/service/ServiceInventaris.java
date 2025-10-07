package com.praktikum.whitebox.service;

import com.praktikum.whitebox.model.Produk;
import com.praktikum.whitebox.repository.RepositoryProduk;

import java.util.List;
import java.util.Optional;

public class ServiceInventaris {

    private final RepositoryProduk repositoryProduk;

    public ServiceInventaris(RepositoryProduk repositoryProduk) {
        this.repositoryProduk = repositoryProduk;
    }

    /**
     * Menambahkan produk baru ke repository.
     * Mengembalikan true jika sukses, false jika produk sudah ada atau data tidak valid.
     */
    public boolean tambahProduk(Produk produk) {
        try {
            if (produk == null || produk.getKode() == null || produk.getKode().isEmpty()) {
                return false;
            }

            Optional<Produk> existing = repositoryProduk.cariByKode(produk.getKode());
            if (existing.isPresent()) {
                return false;
            }

            return repositoryProduk.simpan(produk);
        } catch (Exception e) {
            // Test Exception Handling: melempar ulang untuk diverifikasi
            throw e;
        }
    }

    /**
     * Mengurangi stok produk berdasarkan jumlah keluar.
     * Mengembalikan true jika berhasil, false jika stok tidak cukup atau produk tidak ditemukan.
     */
    public boolean keluarStok(String kodeProduk, int jumlahKeluar) {
        if (kodeProduk == null || kodeProduk.isEmpty() || jumlahKeluar <= 0) {
            return false;
        }

        Optional<Produk> produkOpt = repositoryProduk.cariByKode(kodeProduk);
        if (produkOpt.isEmpty()) {
            return false;
        }

        Produk produk = produkOpt.get();
        if (produk.getStok() < jumlahKeluar) {
            return false;
        }

        int stokBaru = produk.getStok() - jumlahKeluar;
        return repositoryProduk.updateStok(kodeProduk, stokBaru);
    }

    /**
     * Menghitung total nilai inventaris dari semua produk aktif.
     * Total dihitung dari harga * stok setiap produk aktif.
     */
    public double hitungTotalNilaiInventaris() {
        try {
            List<Produk> semuaProduk = repositoryProduk.cariSemua();
            if (semuaProduk == null || semuaProduk.isEmpty()) {
                return 0.0;
            }

            return semuaProduk.stream()
                    .filter(Produk::isAktif)
                    .mapToDouble(p -> p.getHarga() * p.getStok())
                    .sum();
        } catch (Exception e) {
            // Jika repository lempar exception, tangani aman
            return 0.0;
        }
    }

    /**
     * Mengambil daftar produk yang stoknya menipis.
     */
    public List<Produk> getProdukStokMenipis() {
        return repositoryProduk.cariProdukStokMenipis();
    }
}
