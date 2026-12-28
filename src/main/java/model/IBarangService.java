package model;

import java.util.List;

public interface IBarangService {

    void insertBarang(Barang barang);

    List<Barang> getAllBarang();

    Barang getBarangById(String id);

    void deleteBarang(String id);

    void updateBarang(Barang barang);
}
