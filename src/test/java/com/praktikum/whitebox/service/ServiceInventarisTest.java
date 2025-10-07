package com.praktikum.whitebox.service;

import com.praktikum.whitebox.model.Produk;
import com.praktikum.whitebox.repository.RepositoryProduk;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient; // ✅ penting

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = Strictness.LENIENT) // ✅ biar error kayak tadi gak muncul lagi
@DisplayName("Test Service Inventaris dengan Mocking")
public class ServiceInventarisTest {

    @Mock
    private RepositoryProduk mockRepositoryProduk;

    private ServiceInventaris serviceInventaris;
    private Produk produkTest;

    @BeforeEach
    void setUp() {
        serviceInventaris = new ServiceInventaris(mockRepositoryProduk);
        produkTest = new Produk("PROD001", "Laptop Gaming", "Elektronik",
                15000000, 10, 5);
    }

    @Test
    @DisplayName("Tambah produk berhasil - semua kondisi valid")
    void testTambahProdukBerhasil() {
        when(mockRepositoryProduk.cariByKode("PROD001")).thenReturn(Optional.empty());
        when(mockRepositoryProduk.simpan(produkTest)).thenReturn(true);

        boolean hasil = serviceInventaris.tambahProduk(produkTest);

        assertTrue(hasil);
        verify(mockRepositoryProduk).cariByKode("PROD001");
        verify(mockRepositoryProduk).simpan(produkTest);
    }

    @Test
    @DisplayName("Tambah produk gagal - produk sudah ada")
    void testTambahProdukGagalSudahAda() {
        when(mockRepositoryProduk.cariByKode("PROD001")).thenReturn(Optional.of(produkTest));

        boolean hasil = serviceInventaris.tambahProduk(produkTest);

        assertFalse(hasil);
        verify(mockRepositoryProduk).cariByKode("PROD001");
        verify(mockRepositoryProduk, never()).simpan(any(Produk.class));
    }

    @Test
    @DisplayName("Keluar stok berhasil - stok mencukupi")
    void testKeluarStokBerhasil() {
        when(mockRepositoryProduk.cariByKode("PROD001")).thenReturn(Optional.of(produkTest));
        when(mockRepositoryProduk.updateStok("PROD001", 5)).thenReturn(true);

        boolean hasil = serviceInventaris.keluarStok("PROD001", 5);

        assertTrue(hasil);
        verify(mockRepositoryProduk).updateStok("PROD001", 5);
    }

    @Test
    @DisplayName("Keluar stok gagal - stok tidak mencukupi")
    void testKeluarStokGagalStokTidakMencukupi() {
        when(mockRepositoryProduk.cariByKode("PROD001")).thenReturn(Optional.of(produkTest));

        boolean hasil = serviceInventaris.keluarStok("PROD001", 15);

        assertFalse(hasil);
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    @Test
    @DisplayName("Hitung total nilai inventaris")
    void testHitungTotalNilaiInventaris() {
        Produk produk1 = new Produk("PROD001", "Laptop", "Elektronik", 10000000, 2, 1);
        Produk produk2 = new Produk("PROD002", "Mouse", "Elektronik", 500000, 5, 2);
        Produk produkNonAktif = new Produk("PROD003", "Keyboard", "Elektronik", 300000, 3, 1);
        produkNonAktif.setAktif(false);

        List<Produk> semuaProduk = Arrays.asList(produk1, produk2, produkNonAktif);
        when(mockRepositoryProduk.cariSemua()).thenReturn(semuaProduk);

        double totalNilai = serviceInventaris.hitungTotalNilaiInventaris();

        double expected = (10000000 * 2) + (500000 * 5);
        assertEquals(expected, totalNilai, 0.001);
        verify(mockRepositoryProduk).cariSemua();
    }

    @Test
    @DisplayName("Get produk stok menipis")
    void testGetProdukStokMenipis() {
        Produk produkStokMenipis = new Produk("PROD002", "Mouse", "Elektronik", 500000, 3, 5);
        List<Produk> produkMenipis = Collections.singletonList(produkStokMenipis);

        when(mockRepositoryProduk.cariProdukStokMenipis()).thenReturn(produkMenipis);

        List<Produk> hasil = serviceInventaris.getProdukStokMenipis();

        assertEquals(1, hasil.size());
        assertEquals("PROD002", hasil.get(0).getKode());
        verify(mockRepositoryProduk).cariProdukStokMenipis();
    }

    // ✅ Tambahan Test Case — Boundary Value Analysis
    @Test
    @DisplayName("Tambah produk gagal - produk null (BVA)")
    void testTambahProdukNull() {
        boolean hasil = serviceInventaris.tambahProduk(null);
        assertFalse(hasil, "Produk null harus gagal disimpan");
        verify(mockRepositoryProduk, never()).simpan(any());
    }

    @Test
    @DisplayName("Keluar stok gagal - jumlah keluar 0 (BVA)")
    void testKeluarStokJumlahNol() {
        // ✅ ubah ke lenient agar tidak dianggap unnecessary stubbing
        lenient().when(mockRepositoryProduk.cariByKode("PROD001"))
                .thenReturn(Optional.of(produkTest));

        boolean hasil = serviceInventaris.keluarStok("PROD001", 0);
        assertFalse(hasil, "Jumlah keluar 0 seharusnya gagal");
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    // ✅ Tambahan Test Case — Path Coverage
    @Test
    @DisplayName("Keluar stok gagal - produk tidak ditemukan (Path Coverage)")
    void testKeluarStokProdukTidakDitemukan() {
        when(mockRepositoryProduk.cariByKode("PROD999")).thenReturn(Optional.empty());

        boolean hasil = serviceInventaris.keluarStok("PROD999", 5);

        assertFalse(hasil);
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    // ✅ Tambahan Test Case — Exception Handling
    @Test
    @DisplayName("Tambah produk gagal karena repository lempar exception (Exception Handling)")
    void testTambahProdukRepositoryException() {
        when(mockRepositoryProduk.cariByKode("PROD001")).thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () -> serviceInventaris.tambahProduk(produkTest));
        verify(mockRepositoryProduk).cariByKode("PROD001");
    }

    @Test
    @DisplayName("Hitung total nilai inventaris - repository kosong (Path Coverage + Exception Handling)")
    void testHitungTotalNilaiInventarisKosong() {
        when(mockRepositoryProduk.cariSemua()).thenReturn(Collections.emptyList());

        double totalNilai = serviceInventaris.hitungTotalNilaiInventaris();

        assertEquals(0.0, totalNilai, 0.001);
        verify(mockRepositoryProduk).cariSemua();
    }
}
