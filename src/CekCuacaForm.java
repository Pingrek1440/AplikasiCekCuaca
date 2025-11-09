import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.json.*;

public class CekCuacaForm extends JFrame {
    private JComboBox<String> comboKota;
    private JButton btnCek, btnSimpan, btnMuat;
    private JLabel lblCuaca, lblGambar;
    private JTable tabelCuaca;
    private DefaultTableModel model;

    private final String API_KEY = "4b30e90878377657b6d1bcbca59b4fb9";
    
    public CekCuacaForm() {
        setTitle("Aplikasi Cek Cuaca");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(650, 500);
        setLayout(new BorderLayout());

        // 🔹 Panel atas untuk input
        JPanel panelAtas = new JPanel();
        panelAtas.add(new JLabel("Pilih Kota: "));
        comboKota = new JComboBox<>(new String[]{"Jakarta", "Bandung", "Surabaya", "Denpasar"});
        panelAtas.add(comboKota);
        btnCek = new JButton("Cek Cuaca");
        panelAtas.add(btnCek);
        add(panelAtas, BorderLayout.NORTH);

        // 🔹 Panel tengah untuk hasil
        JPanel panelTengah = new JPanel(new BorderLayout());
        lblCuaca = new JLabel("Hasil cuaca akan ditampilkan di sini", SwingConstants.CENTER);
        lblCuaca.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGambar = new JLabel("", SwingConstants.CENTER);
        panelTengah.add(lblCuaca, BorderLayout.NORTH);
        panelTengah.add(lblGambar, BorderLayout.CENTER);
        add(panelTengah, BorderLayout.CENTER);

        // 🔹 Panel bawah untuk tabel dan tombol simpan/muat
        model = new DefaultTableModel(new Object[]{"Kota", "Suhu (°C)", "Kondisi"}, 0);
        tabelCuaca = new JTable(model);
        add(new JScrollPane(tabelCuaca), BorderLayout.SOUTH);

        JPanel panelBawah = new JPanel();
        btnSimpan = new JButton("Simpan ke File");
        btnMuat = new JButton("Muat dari File");
        panelBawah.add(btnSimpan);
        panelBawah.add(btnMuat);
        add(panelBawah, BorderLayout.PAGE_END);

        // 🔹 Event tombol
        btnCek.addActionListener(e -> cekCuaca());
        btnSimpan.addActionListener(e -> simpanData());
        btnMuat.addActionListener(e -> muatData());

        // 🔹 ItemListener untuk perubahan kota
        comboKota.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                lblCuaca.setText("Kota dipilih: " + comboKota.getSelectedItem());
            }
        });
    }
    
    private void cekCuaca() {
        String kota = comboKota.getSelectedItem().toString();
        try {
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + URLEncoder.encode(kota, StandardCharsets.UTF_8)
                    + "&appid=" + API_KEY + "&units=metric&lang=id";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
            reader.close();

            JSONObject obj = new JSONObject(result.toString());
            double suhu = obj.getJSONObject("main").getDouble("temp");
            String kondisi = obj.getJSONArray("weather").getJSONObject(0).getString("main");

            // Tampilkan di label
            lblCuaca.setText("Cuaca di " + kota + ": " + kondisi + " (" + suhu + "°C)");
            tampilkanGambar(kondisi);

            // Tambahkan ke tabel
            model.addRow(new Object[]{kota, suhu, kondisi});

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca.\nPastikan koneksi internet dan API key benar.");
        }
    }
    
    private void tampilkanGambar(String kondisi) {
        String file = "";
        kondisi = kondisi.toLowerCase();
        if (kondisi.contains("rain")) file = "hujan.png";
        else if (kondisi.contains("cloud")) file = "berawan.png";
        else if (kondisi.contains("clear")) file = "cerah.png";
        else file = "lainnya.png";

        ImageIcon icon = new ImageIcon("src/images/" + file);
        Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        lblGambar.setIcon(new ImageIcon(img));
    }
    
    private void simpanData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("data_cuaca.csv"))) {
            for (int i = 0; i < model.getRowCount(); i++) {
                writer.write(model.getValueAt(i, 0) + "," + model.getValueAt(i, 1) + "," + model.getValueAt(i, 2));
                writer.newLine();
            }
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke data_cuaca.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data.");
        }
    }
    
    private void muatData() {
        try (BufferedReader reader = new BufferedReader(new FileReader("data_cuaca.csv"))) {
            model.setRowCount(0);
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3)
                    model.addRow(new Object[]{parts[0], parts[1], parts[2]});
            }
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat dari data_cuaca.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data.");
        }
    }
    
private void tampilkanGambarCuaca(String kondisi) {
    String pathGambar = "/images/cerah.JPEG";

    if (kondisi.contains("cloud")) {
        pathGambar = "/images/Berawan.JPG";
    } else if (kondisi.contains("rain")) {
        pathGambar = "/images/Hujan.JPEG";
    } else if (kondisi.contains("storm")) {
        pathGambar = "/images/Badai.JPG";
    } else if (kondisi.contains("fog") || kondisi.contains("mist")) {
        pathGambar = "/images/Berkabut.JPEG";
    }

    lblGambarCuaca.setIcon(new javax.swing.ImageIcon(getClass().getResource(pathGambar)));
}

    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CekCuacaForm().setVisible(true));
    }
}
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("jLabel1");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jButton1.setText("jButton1");

        jLabel2.setText("jLabel2");

        jLabel3.setText("jLabel3");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 192, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(155, 155, 155))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 90, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
