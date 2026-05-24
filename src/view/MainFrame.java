/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import controller.KaryawanController;
import controller.PenggajianController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
/**
 *
 * @author purcell
 */
public class MainFrame extends JFrame{
    // Komponen GUI
    private JTable tblKaryawan;
    private JTextField txtNip, txtNama, txtGajiPokok, txtBonus, txtJamKerja, txtCari;
    private JComboBox<String> cmbJenisKontrak;
    private JButton btnTambah, btnUpdate, btnHapus, btnRefresh, btnCari, btnHitungGaji;
    private JTextArea txtAreaHasil;
    private JTabbedPane tabPane;
    
    private KaryawanController karyawanController;
    private PenggajianController penggajianController;
    
    public MainFrame() {
        setTitle("Sistem Penggajian Karyawan");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initControllers();
        initComponents();
        loadData();
        
        setVisible(true);
    }
    
    private void initControllers() {
        karyawanController = new KaryawanController(this);
        penggajianController = new PenggajianController(this);
    }
    
    private void initComponents() {
        // Membuat Tabbed Pane
        tabPane = new JTabbedPane();
        
        // ========== TAB 1: DATA KARYAWAN ==========
        JPanel panelData = new JPanel(new BorderLayout(10, 10));
        panelData.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // TABLE
        tblKaryawan = new JTable();
        tblKaryawan.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "NIP", "Nama", "Jenis", "Gaji Pokok", "Bonus", "Jam Kerja"}
        ));
        JScrollPane scrollTable = new JScrollPane(tblKaryawan);
        panelData.add(scrollTable, BorderLayout.CENTER);
        
        // FORM INPUT
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Karyawan"));
        
        panelForm.add(new JLabel("NIP:"));
        txtNip = new JTextField();
        panelForm.add(txtNip);
        
        panelForm.add(new JLabel("Nama:"));
        txtNama = new JTextField();
        panelForm.add(txtNama);
        
        panelForm.add(new JLabel("Jenis Kontrak:"));
        cmbJenisKontrak = new JComboBox<>(new String[]{"Tetap", "Paruh Waktu"});
        panelForm.add(cmbJenisKontrak);
        
        panelForm.add(new JLabel("Gaji Pokok/Bonus/Jam:"));
        JPanel panelInline = new JPanel(new GridLayout(1, 3, 5, 0));
        txtGajiPokok = new JTextField();
        txtBonus = new JTextField();
        txtJamKerja = new JTextField();
        panelInline.add(txtGajiPokok);
        panelInline.add(txtBonus);
        panelInline.add(txtJamKerja);
        panelForm.add(panelInline);
        
        // BUTTON PANEL
        JPanel panelButton = new JPanel(new FlowLayout());
        btnTambah = new JButton("Tambah");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");
        btnCari = new JButton("Cari");
        txtCari = new JTextField(10);
        
        panelButton.add(btnTambah);
        panelButton.add(btnUpdate);
        panelButton.add(btnHapus);
        panelButton.add(btnRefresh);
        panelButton.add(new JLabel("Cari:"));
        panelButton.add(txtCari);
        panelButton.add(btnCari);
        
        // Gabungkan ke panelData
        JPanel panelBottom = new JPanel(new BorderLayout());
        panelBottom.add(panelForm, BorderLayout.NORTH);
        panelBottom.add(panelButton, BorderLayout.SOUTH);
        panelData.add(panelBottom, BorderLayout.SOUTH);
        
        // ========== TAB 2: PENGGAJIAN ==========
        JPanel panelGaji = new JPanel(new BorderLayout(10, 10));
        panelGaji.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        btnHitungGaji = new JButton("Hitung Semua Gaji (MULTITHREAD)");
        btnHitungGaji.setFont(new Font("Arial", Font.BOLD, 14));
        btnHitungGaji.setBackground(new Color(0, 153, 204));
        btnHitungGaji.setForeground(Color.WHITE);
        
        txtAreaHasil = new JTextArea();
        txtAreaHasil.setEditable(false);
        txtAreaHasil.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollHasil = new JScrollPane(txtAreaHasil);
        
        panelGaji.add(btnHitungGaji, BorderLayout.NORTH);
        panelGaji.add(scrollHasil, BorderLayout.CENTER);
        
        // Add tabs
        tabPane.addTab("Data Karyawan", panelData);
        tabPane.addTab("Penggajian", panelGaji);
        
        add(tabPane);
        
        // Event Listeners
        btnTambah.addActionListener(e -> tambahKaryawan());
        btnUpdate.addActionListener(e -> updateKaryawan());
        btnHapus.addActionListener(e -> hapusKaryawan());
        btnRefresh.addActionListener(e -> loadData());
        btnCari.addActionListener(e -> cariKaryawan());
        btnHitungGaji.addActionListener(e -> {
            txtAreaHasil.setText("");
            penggajianController.hitungGajiSemuaKaryawan();
        });
        
        tblKaryawan.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tblKaryawan.getSelectedRow();
                if (row >= 0) {
                    txtNip.setText(tblKaryawan.getValueAt(row, 1).toString());
                    txtNama.setText(tblKaryawan.getValueAt(row, 2).toString());
                    cmbJenisKontrak.setSelectedItem(tblKaryawan.getValueAt(row, 3).toString());
                    
                    if (tblKaryawan.getValueAt(row, 3).equals("Tetap")) {
                        txtGajiPokok.setText(tblKaryawan.getValueAt(row, 4).toString());
                        txtBonus.setText(tblKaryawan.getValueAt(row, 5).toString());
                        txtJamKerja.setText("");
                    } else {
                        txtGajiPokok.setText("");
                        txtBonus.setText("");
                        txtJamKerja.setText(tblKaryawan.getValueAt(row, 6).toString());
                    }
                }
            }
        });
        
        cmbJenisKontrak.addActionListener(e -> updateFormVisibility());
        updateFormVisibility();
    }
    
    private void updateFormVisibility() {
        boolean isTetap = cmbJenisKontrak.getSelectedItem().equals("Tetap");
        txtGajiPokok.setEnabled(isTetap);
        txtBonus.setEnabled(isTetap);
        txtJamKerja.setEnabled(!isTetap);
        txtGajiPokok.setBackground(isTetap ? Color.WHITE : Color.LIGHT_GRAY);
        txtBonus.setBackground(isTetap ? Color.WHITE : Color.LIGHT_GRAY);
        txtJamKerja.setBackground(!isTetap ? Color.WHITE : Color.LIGHT_GRAY);
    }
    
    private void tambahKaryawan() {
        if (txtNip.getText().isEmpty() || txtNama.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIP dan Nama harus diisi!");
            return;
        }
        
        double gajiPokok = 0, bonus = 0;
        int jamKerja = 0;
        
        if (cmbJenisKontrak.getSelectedItem().equals("Tetap")) {
            try {
                gajiPokok = Double.parseDouble(txtGajiPokok.getText());
                bonus = Double.parseDouble(txtBonus.getText());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Gaji Pokok dan Bonus harus angka!");
                return;
            }
        } else {
            try {
                jamKerja = Integer.parseInt(txtJamKerja.getText());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Jam Kerja harus angka!");
                return;
            }
        }
        
        karyawanController.tambahKaryawan(
            txtNip.getText(), txtNama.getText(),
            cmbJenisKontrak.getSelectedItem().toString(),
            gajiPokok, bonus, jamKerja
        );
        
        loadData();
        clearForm();
    }
    
    private void updateKaryawan() {
        int row = tblKaryawan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diupdate!");
            return;
        }
        
        int id = (int) tblKaryawan.getValueAt(row, 0);
        
        double gajiPokok = 0, bonus = 0;
        int jamKerja = 0;
        
        if (cmbJenisKontrak.getSelectedItem().equals("Tetap")) {
            gajiPokok = Double.parseDouble(txtGajiPokok.getText());
            bonus = Double.parseDouble(txtBonus.getText());
        } else {
            jamKerja = Integer.parseInt(txtJamKerja.getText());
        }
        
        karyawanController.updateKaryawan(
            id, txtNip.getText(), txtNama.getText(),
            cmbJenisKontrak.getSelectedItem().toString(),
            gajiPokok, bonus, jamKerja
        );
        
        loadData();
        clearForm();
    }
    
    private void hapusKaryawan() {
        int row = tblKaryawan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        
        int id = (int) tblKaryawan.getValueAt(row, 0);
        karyawanController.hapusKaryawan(id);
        loadData();
        clearForm();
    }
    
    private void cariKaryawan() {
        String keyword = txtCari.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
        } else {
            // Implementasi search bisa ditambahkan
            JOptionPane.showMessageDialog(this, "Mencari: " + keyword);
        }
    }
    
    private void loadData() {
        karyawanController.loadDataKeTabel();
    }
    
    private void clearForm() {
        txtNip.setText("");
        txtNama.setText("");
        txtGajiPokok.setText("");
        txtBonus.setText("");
        txtJamKerja.setText("");
        cmbJenisKontrak.setSelectedIndex(0);
        txtCari.setText("");
        tblKaryawan.clearSelection();
    }
    
    public void tampilkanHasilPenggajian(String pesan) {
        txtAreaHasil.append(pesan);
        txtAreaHasil.setCaretPosition(txtAreaHasil.getDocument().getLength());
    }
    
    public void aktifkanTombolHitung(boolean aktif) {
        btnHitungGaji.setEnabled(aktif);
    }
    
    public DefaultTableModel getTableModel() {
        return (DefaultTableModel) tblKaryawan.getModel();
    }
}
