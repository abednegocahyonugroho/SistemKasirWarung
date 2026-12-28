package controller;

import exception.ApiException;
import model.Barang;
import model.IBarangService;
import view.IBarangView;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class BarangController {

    // DIP: Bergantung pada Interface (abstraksi), bukan class konkret
    private final IBarangView view;
    private final IBarangService service;

    public BarangController(IBarangView view, IBarangService service) {
        this.view = view;
        this.service = service;

        loadTable();

        view.addSimpanListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simpanData();
            }
        });

        view.addClearListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        view.addHapusListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusData();
            }
        });

        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = view.getTable().getSelectedRow();
                if (selectedRow != -1) {
                    view.getTextIdBarang().setText(view.getTable().getValueAt(selectedRow, 0).toString());
                    view.getTextNamaBarang().setText(view.getTable().getValueAt(selectedRow, 1).toString());
                    view.getTextHarga().setText(view.getTable().getValueAt(selectedRow, 2).toString());
                    view.getTextStok().setText(view.getTable().getValueAt(selectedRow, 3).toString());
                    view.getTextBatasMin().setText(view.getTable().getValueAt(selectedRow, 4).toString());

                    // ID dikunci karena Primary Key tidak boleh diubah
                    view.getTextIdBarang().setEditable(false);
                }
            }
        });
    }

    private void simpanData() {
        try {
            String id = view.getTextIdBarang().getText().trim();
            String nama = view.getTextNamaBarang().getText().trim();
            String hargaText = view.getTextHarga().getText().trim();
            String stokText = view.getTextStok().getText().trim();
            String batasMinText = view.getTextBatasMin().getText().trim();

            if (id.isEmpty() || nama.isEmpty() || hargaText.isEmpty()
                    || stokText.isEmpty() || batasMinText.isEmpty()) {
                JOptionPane.showMessageDialog(parentComponent(), "Semua kolom harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int harga = Integer.parseInt(hargaText);
            int stok = Integer.parseInt(stokText);
            int batasMin = Integer.parseInt(batasMinText);

            if (harga < 0 || stok < 0 || batasMin < 0) {
                JOptionPane.showMessageDialog(parentComponent(), "Harga, Stok, dan Batas Min tidak boleh negatif!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Barang barang = new Barang(id, nama, harga, stok, batasMin);

            // Cek keberadaan data langsung ke endpoint GET /api/barang/{id}
            boolean isUpdate = service.getBarangById(id) != null;

            if (isUpdate) {
                service.updateBarang(barang);
                JOptionPane.showMessageDialog(parentComponent(), "Data Barang Berhasil Diubah!");
            } else {
                service.insertBarang(barang);
                JOptionPane.showMessageDialog(parentComponent(), "Data Barang Berhasil Disimpan!");
            }

            clearForm();
            loadTable();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parentComponent(), "Kolom Harga, Stok, dan Batas Min harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        } catch (ApiException ex) {
            JOptionPane.showMessageDialog(parentComponent(), ex.getMessage(), "Error Server API", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentComponent(), "Terjadi kesalahan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusData() {
        int selectedRow = view.getTable().getSelectedRow();

        if (selectedRow != -1) {
            String id = view.getTable().getValueAt(selectedRow, 0).toString();
            String nama = view.getTable().getValueAt(selectedRow, 1).toString();

            int konfirmasi = JOptionPane.showConfirmDialog(
                    parentComponent(),
                    "Apakah Anda yakin ingin menghapus barang '" + nama + "' (ID: " + id + ")?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi == JOptionPane.YES_OPTION) {
                try {
                    service.deleteBarang(id);
                    JOptionPane.showMessageDialog(parentComponent(), "Data berhasil dihapus!");
                    clearForm();
                    loadTable();
                } catch (ApiException ex) {
                    JOptionPane.showMessageDialog(parentComponent(), ex.getMessage(), "Error Server API", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(parentComponent(), "Pilih data di tabel yang ingin dihapus terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearForm() {
        view.getTextIdBarang().setText("");
        view.getTextNamaBarang().setText("");
        view.getTextHarga().setText("");
        view.getTextStok().setText("");
        view.getTextBatasMin().setText("");
        view.getTextIdBarang().setEditable(true);
    }

    private void loadTable() {
        view.getTableModel().setRowCount(0);
        try {
            List<Barang> listBarang = service.getAllBarang();

            for (Barang b : listBarang) {
                Object[] row = {
                    b.getIdBarang(),
                    b.getNamaBarang(),
                    b.getHargaJual(),
                    b.getStokBarang(),
                    b.getBatasStokMinimum()
                };
                view.getTableModel().addRow(row);
            }
        } catch (ApiException ex) {
            JOptionPane.showMessageDialog(parentComponent(), ex.getMessage(), "Gagal Memuat Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Component parentComponent() {
        return (Component) view;
    }
}
