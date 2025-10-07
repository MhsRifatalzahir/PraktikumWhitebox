package com.praktikum.whitebox.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Class Produk - White Box Testing")
public class ProdukTest {
    private Produk produk;

    @BeforeEach
    void setUp() {
        produk = new Produk("PROD001",
                "Laptop Gaming",
                "Elektronik",
                15000000,
                10,
                5);
    }

    @Test
    @DisplayName("Test status stok - stok aman")
    void testStokAman() {
        produk.setStok(10);
        produk.setStokMinimum(5);

        assertTrue(produk.isStokAman());
        assertFalse(produk.isStokMenipis());
        assertFalse(produk.isStokHabis());
    }

    @Test
    @DisplayName("Test status stok - stok menipis")
    void testStokMenipis() {
        produk.setStok(5);
        produk.setStokMinimum(5);

        assertFalse(produk.isStokAman());
        assertTrue(produk.isStokMenipis());
        assertFalse(produk.isStokHabis());
    }

    @Test
    @DisplayName("Test status stok - stok habis")
    void testStokHabis() {
        produk.setStok(0);
        produk.setStokMinimum(5);

        assertFalse(produk.isStokAman());
        assertFalse(produk.isStokMenipis());
        assertTrue(produk.isStokHabis());
    }

    @ParameterizedTest
    @DisplayName("Test kurangi stok dengan berbagai nilai")
    @CsvSource({
            "5, 5",
            "3, 7",
            "10, 0"
    })
    void testKurangiStokValid(int jumlah, int expectedStok) {
        produk.kurangiStok(jumlah);
        assertEquals(expectedStok, produk.getStok());
    }

    @Test
    @DisplayName("Test kurangi stok - jumlah negatif")
    void testKurangiStokNegatif() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.kurangiStok(-5);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test kurangi stok - stok tidak mencukupi")
    void testKurangiStokTidakMencukupi() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.kurangiStok(15);
                });
        assertEquals("Stok tidak mencukupi", exception.getMessage());
    }

    @Test
    @DisplayName("Test tambah stok valid")
    void testTambahStokValid() {
        produk.tambahStok(5);
        assertEquals(15, produk.getStok());
    }

    @Test
    @DisplayName("Test tambah stok - jumlah negatif")
    void testTambahStokNegatif() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.tambahStok(-5);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @ParameterizedTest
    @DisplayName("Test hitung total harga")
    @CsvSource({
            "1, 15000000",
            "2, 30000000",
            "5, 75000000"
    })
    void testHitungTotalHarga(int jumlah, double expectedTotal) {
        double total = produk.hitungTotalHarga(jumlah);
        assertEquals(expectedTotal, total, 0.001);
    }

    @Test
    @DisplayName("Test hitung total harga - jumlah negatif")
    void testHitungTotalHargaNegatif() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.hitungTotalHarga(-1);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test equals dan hashCode")
    void testEqualsAndHashCode() {
        Produk produk1 = new Produk("PROD001", "Laptop", "Elektronik",
                1000000, 5, 2);
        Produk produk2 = new Produk("PROD001", "Laptop Baru",
                "Elektronik", 1200000, 3, 1);
        Produk produk3 = new Produk("PROD002", "Mouse", "Elektronik",
                50000, 10, 5);

        assertEquals(produk1, produk2);
        assertNotEquals(produk1, produk3);
        assertEquals(produk1.hashCode(), produk2.hashCode());
    }

    // ==============================================================
    // === Test Cases Tambahan ==========
    // ==============================================================

    // === Tambahan Test ===
    @Test
    @DisplayName("Boundary Test - stok sama dengan stok minimum (batas menipis)")
    void testBoundaryStokSamaDenganMinimum() {
        produk.setStok(5);
        produk.setStokMinimum(5);
        assertTrue(produk.isStokMenipis());
        assertFalse(produk.isStokAman());
        assertFalse(produk.isStokHabis());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Boundary Test - stok tepat 1 di atas stok minimum")
    void testBoundaryStokTepatDiAtasMinimum() {
        produk.setStok(6);
        produk.setStokMinimum(5);
        assertTrue(produk.isStokAman());
        assertFalse(produk.isStokMenipis());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Boundary Test - stok tepat 1 di bawah stok minimum")
    void testBoundaryStokTepatDiBawahMinimum() {
        produk.setStok(4);
        produk.setStokMinimum(5);
        assertFalse(produk.isStokAman());
        assertTrue(produk.isStokMenipis());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Path Coverage - kurangi stok sampai habis secara bertahap")
    void testKurangiStokBertahapSampaiHabis() {
        produk.kurangiStok(3);
        assertEquals(7, produk.getStok());
        produk.kurangiStok(7);
        assertEquals(0, produk.getStok());
        assertTrue(produk.isStokHabis());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Exception Handling - tambah stok dengan 0")
    void testTambahStokNol() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            produk.tambahStok(0);
        });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Exception Handling - kurangi stok dengan 0")
    void testKurangiStokNol() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            produk.kurangiStok(0);
        });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Path Coverage - hitung total harga dengan 0")
    void testHitungTotalHargaNol() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            produk.hitungTotalHarga(0);
        });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Path Coverage - equals method untuk objek null dan berbeda tipe")
    void testEqualsDenganNullDanTipeLain() {
        assertNotEquals(produk, null);
        assertNotEquals(produk, "string");
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Path Coverage - equals dengan objek diri sendiri")
    void testEqualsDenganDiriSendiri() {
        assertEquals(produk, produk);
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Boundary Test - harga produk negatif (exception)")
    void testSetHargaNegatif() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Produk("PROD005", "Barang Ilegal", "Kategori", -1000, 5, 2);
        });
        assertEquals("Harga tidak boleh negatif", exception.getMessage());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Boundary Test - stok negatif (exception)")
    void testSetStokNegatif() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Produk("PROD006", "Barang Aneh", "Kategori", 10000, -5, 2);
        });
        assertEquals("Stok tidak boleh negatif", exception.getMessage());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Boundary Test - stok minimum negatif (exception)")
    void testSetStokMinimumNegatif() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Produk("PROD007", "Barang Error", "Kategori", 10000, 5, -1);
        });
        assertEquals("Stok minimum tidak boleh negatif", exception.getMessage());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Test getter dan setter semua field Produk")
    void testGetterSetter() {
        produk.setKode("PROD123");
        produk.setNama("Monitor");
        produk.setKategori("Elektronik");
        produk.setHarga(2000000);
        produk.setStok(8);
        produk.setStokMinimum(2);

        assertEquals("PROD123", produk.getKode());
        assertEquals("Monitor", produk.getNama());
        assertEquals("Elektronik", produk.getKategori());
        assertEquals(2000000, produk.getHarga());
        assertEquals(8, produk.getStok());
        assertEquals(2, produk.getStokMinimum());
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Test equals jika kode produk bernilai null")
    void testEqualsKodeNull() {
        Produk produkNullKode1 = new Produk(null, "Barang", "Elektronik", 10000, 1, 1);
        Produk produkNullKode2 = new Produk(null, "Barang", "Elektronik", 20000, 2, 1);
        assertEquals(produkNullKode1, produkNullKode2);
    }

    // === Tambahan Test ===
    @Test
    @DisplayName("Test hashCode tetap konsisten untuk objek sama")
    void testHashCodeKonsisten() {
        int hash1 = produk.hashCode();
        int hash2 = produk.hashCode();
        assertEquals(hash1, hash2);
    }
}
