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
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author purcell
 */
public class KaryawanController {
    private MainFrame view;
    
    public KaryawanController(MainFrame view) {
        this.view = view;
    }
    
    // CREATE
    public boolean tambahKaryawan(String nip, String nama, String jenisKontrak, 
                                  double gajiPokok, double bonus, int jamKerja) {
        String sql = "INSERT INTO karyawan (nip, nama, jenis_kontrak, gaji_pokok, bonus, jam_kerja) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, nip);
            pstmt.setString(2, nama);
            pstmt.setString(3, jenisKontrak);
            pstmt.setDouble(4, gajiPokok);
            pstmt.setDouble(5, bonus);
            pstmt.setInt(6, jamKerja);
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(view, "Data karyawan berhasil ditambahkan!");
                return true;
            }
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(view, "NIP sudah terdaftar!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return false;
    }
    
    // READ (Load all data ke tabel)
    public void loadDataKeTabel() {
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0); // Clear existing data
        
        String sql = "SELECT * FROM karyawan ORDER BY id";
        
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("nip"),
                    rs.getString("nama"),
                    rs.getString("jenis_kontrak"),
                    rs.getDouble("gaji_pokok"),
                    rs.getDouble("bonus"),
                    rs.getInt("jam_kerja")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error loading data: " + e.getMessage(), 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // UPDATE
    public boolean updateKaryawan(int id, String nip, String nama, String jenisKontrak,
                                  double gajiPokok, double bonus, int jamKerja) {
        String sql = "UPDATE karyawan SET nip=?, nama=?, jenis_kontrak=?, "
                   + "gaji_pokok=?, bonus=?, jam_kerja=? WHERE id=?";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, nip);
            pstmt.setString(2, nama);
            pstmt.setString(3, jenisKontrak);
            pstmt.setDouble(4, gajiPokok);
            pstmt.setDouble(5, bonus);
            pstmt.setInt(6, jamKerja);
            pstmt.setInt(7, id);
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(view, "Data karyawan berhasil diupdate!");
                return true;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
    
    // DELETE
    public boolean hapusKaryawan(int id) {
        int confirm = JOptionPane.showConfirmDialog(view, 
                        "Yakin ingin menghapus karyawan ini?", 
                        "Konfirmasi", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM karyawan WHERE id=?";
            try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
                pstmt.setInt(1, id);
                int affected = pstmt.executeUpdate();
                if (affected > 0) {
                    JOptionPane.showMessageDialog(view, "Data karyawan berhasil dihapus!");
                    return true;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return false;
    }
    
    // PENCARIAN
    public void searchAndLoadToTable(String keyword) {
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0); // Clear existing data
        
        String sql = "SELECT * FROM karyawan WHERE nip LIKE ? OR nama LIKE ? ORDER BY id";
        
        try (PreparedStatement pstmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("nip"),
                    rs.getString("nama"),
                    rs.getString("jenis_kontrak"),
                    rs.getDouble("gaji_pokok"),
                    rs.getDouble("bonus"),
                    rs.getInt("jam_kerja")
                };
                model.addRow(row);
                count++;
            }
            rs.close();
            
            // JIKA DATA TIDAK DITEMUKAN
            if (count == 0) {
                JOptionPane.showMessageDialog(view, 
                    "Tidak ditemukan data dengan kata kunci: " + keyword,
                    "Hasil Pencarian", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error searching: " + e.getMessage(), 
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Method untuk reset pencarian (tampilkan semua data)
    public void resetSearch() {
        loadDataKeTabel();
    }
}