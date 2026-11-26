CREATE DATABASE IF NOT EXISTS toko_kopi;
USE toko_kopi;

CREATE TABLE IF NOT EXISTS barang (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    harga DOUBLE NOT NULL,
    stok INT NOT NULL
);

INSERT INTO barang (nama, harga, stok) VALUES 
('Kopi Kenangan Mantan (Reguler)', 19000, 25),
('Japanese Iced Coffee (V60)', 25000, 15),
('Caramel Macchiato', 28000, 20),
('Iced Americano', 18000, 30),
('Caffe Latte', 24000, 20),
('Matcha Espresso Fusion', 30000, 12),
('Kopi Susu Gula Aren', 20000, 35);
