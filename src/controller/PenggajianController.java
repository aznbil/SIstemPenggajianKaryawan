/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.*;
import view.MainFrame;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
/**
 *
 * @author purcell
 */
public class PenggajianController {
    private MainFrame view;
    
    public PenggajianController(MainFrame view) {
        this.view = view;
    }
    
    // MULTITHREADING DI SINI!
    public void hitungGajiSemuaKaryawan() {
        // Ambil semua karyawan dari database
        List<Karyawan> daftarKaryawan = getAllKaryawanFromDB();
        
        if (daftarKaryawan.isEmpty()) {
            view.tampilkanHasilPenggajian("Tidak ada data karyawan!\n");
            return;
        }
        
        view.tampilkanHasilPenggajian("=== MULAI PERHITUNGAN GAJI (MULTITHREAD) ===\n");
        view.tampilkanHasilPenggajian("Memproses " + daftarKaryawan.size() + " karyawan...\n");
        
        // Buat list untuk menampung thread
        List<Thread> threads = new ArrayList<>();
        
        // Loop setiap karyawan, buat thread terpisah
        for (Karyawan k : daftarKaryawan) {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    // Simulasi proses perhitungan (bisa diganti dengan proses berat)
                    try {
                        Thread.sleep(1000); // Simulasi waktu proses
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    
                    double gaji = k.hitungGaji();
                    String hasil = String.format("✓ [Thread-%d] %s (%s) : Rp %,.2f", 
                                        Thread.currentThread().getId(),
                                        k.getNama(), 
                                        k.getJenisKontrak(),
                                        gaji);
                    
                    // Update GUI (harus pakai SwingUtilities karena dari thread lain)
                    SwingUtilities.invokeLater(() -> {
                        view.tampilkanHasilPenggajian(hasil + "\n");
                    });
                }
            });
            
            thread.start();
            threads.add(thread);
        }
        
        // Thread untuk menunggu semua selesai
        Thread waitingThread = new Thread(() -> {
            for (Thread t : threads) {
                try {
                    t.join(); // Tunggu semua thread selesai
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            
            SwingUtilities.invokeLater(() -> {
                view.tampilkanHasilPenggajian("\n=== SELESAI! Semua gaji berhasil dihitung ===\n");
                view.aktifkanTombolHitung(true);
            });
        });
        waitingThread.start();
        
        view.aktifkanTombolHitung(false);
    }
    
    // Ambil semua karyawan dari database
    private List<Karyawan> getAllKaryawanFromDB() {
        List<Karyawan> list = new ArrayList<>();
        String sql = "SELECT * FROM karyawan";
        
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Karyawan k;
                if (rs.getString("jenis_kontrak").equals("Tetap")) {
                    k = new KaryawanTetap(
                        rs.getString("nip"),
                        rs.getString("nama"),
                        rs.getDouble("gaji_pokok"),
                        rs.getDouble("bonus")
                    );
                } else {
                    k = new KaryawanParuhWaktu(
                        rs.getString("nip"),
                        rs.getString("nama"),
                        rs.getInt("jam_kerja")
                    );
                }
                k.setId(rs.getInt("id"));
                list.add(k);
            }
        } catch (SQLException e) {
            view.tampilkanHasilPenggajian("Error loading data: " + e.getMessage() + "\n");
        }
        return list;
    }
    
    // Hitung gaji single karyawan (tanpa thread)
    public double hitungGajiSingle(Karyawan karyawan) {
        return karyawan.hitungGaji();
    }
}
