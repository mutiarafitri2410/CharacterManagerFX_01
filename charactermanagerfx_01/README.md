# Character Manager FX v0.7 — Kelompok [Kode Kelompok]

Migrasi Character Manager dari Swing (v0.6) ke JavaFX + FXML (v0.7).
Mata Kuliah Java Visual (SIH-6406) · UNPRI Prodi Sistem Informasi.

## Anggota dan Peran
| Nama | NIM | Peran | Username GitHub | Branch |
|------|-----|-------|-----------------|--------|
| Alga Vancany Yunita Purba (ketua) | 253303621269 | Controller Manager | algavanchany-png | feature/controller |
| Arini Balqis | 253303621263 | Model Manager | arinibalqis | feature/model |
| Mutiara Fitri Salbilla Harahap | 253303621258 | View Manager | mutiarafitri2410 | feature/view |

## Teknologi
Java 17 · JavaFX 21 · Maven · Scene Builder · VS Code

## Cara Menjalankan
    git clone https://github.com/algavanchany-png/CHARACTER-MANAGER-FX01.git
    cd CHARACTER-MANAGER-FX01
    git checkout v0.7
    cd CharacterManagerFX
    mvn javafx:run

Uji Model tanpa GUI:

    mvn compile
    java -cp target/classes check.ModelCheck

## Struktur Project
    CharacterManagerFX/
      pom.xml                                   (Controller Manager)
      README.md, CONTRACT.md                    (bersama, lewat PR)
      src/main/java/
        app/CharacterManagerApp.java            (Controller Manager)
        controller/CharacterController.java     (Controller Manager)
        model/Character.java                    (Model Manager)
        model/CharacterType.java                (Model Manager)
        model/CharacterManager.java             (Model Manager)
        check/ModelCheck.java                   (Model Manager)
      src/main/resources/view/
        CharacterView.fxml                      (View Manager)

## Alur MVC (tombol Simpan)
View (klik Simpan) -> Controller.handleSave() -> Model.addCharacter()
-> Controller.refreshList() -> View (kartu dan bar status diperbarui)

| No | Lapisan | Yang terjadi |
|----|---------|--------------|
| 1 | View | Pengguna mengisi form lalu klik Simpan (`onAction="#handleSave"`) |
| 2 | Controller | `handleSave()` membaca input, `trim()`, lalu `validateName()` |
| 3 | Controller | `Integer.parseInt(level)`, `NumberFormatException` ditangkap |
| 4 | Controller -> Model | `isNameTaken(name)` untuk menolak nama duplikat |
| 5 | Model | `new Character(name, type, level)` memvalidasi tipe dan level 1–99 |
| 6 | Model | `addCharacter()` menyimpan dan mengembalikan `true` |
| 7 | Controller -> View | `refreshList()` membaca `getAllCharacters()`, `getTotalCharacters()`, `getAverageLevel()` lalu menggambar ulang kartu dan bar status |

## Screenshot
![Aplikasi kosong](docs/01-kosong.png)
![Aplikasi berisi data](docs/02-data.png)
![Pesan error validasi](docs/03-error.png)
![Scene Builder dengan panel Hierarchy](docs/04-scene-builder.png)

## Bukti Model Bersih

### diff terhadap v0.6
Perintah: `diff -r [folder-v0.6]/model src/main/java/model`

Hasil:

    [tempel hasil di sini]

Penambahan: `getAverageLevel()` [ditambahkan di sprint ini / sudah ada sejak v0.6].

### grep import GUI
Perintah: `grep -rn "javafx\|javax.swing" src/main/java/model`

Hasil: (kosong)

### ModelCheck
    [tempel output java -cp target/classes check.ModelCheck]

## Perluasan dan Mini-Challenge
| Fitur | View | Controller | Model | Alasan lapisan |
|-------|------|------------|-------|----------------|
| Tombol Reset | Button `onAction="#handleReset"` | `handleReset()` mengosongkan input dan pesan | — | Reset hanya mengubah tampilan, data tidak disentuh |
| Rata-rata level | Label `averageLabel` | memanggil `getAverageLevel()` di `refreshList()` | `getAverageLevel()` | Hitungan adalah aturan data, jadi ada di Model dan bisa diuji lewat ModelCheck |
| Filter "Tampilkan hanya MAGE" + pesan daftar kosong | CheckBox `mageOnlyCheckBox` | `handleFilterChange()` dan penyaringan di `refreshList()` | — (memakai `getAllCharacters()`) | Filter hanya memilih apa yang ditampilkan, bukan mengubah data, dan sprint ini melarang method Model baru |

## Tabel Uji
| No | Input (nama / tipe / level) | Hasil diharapkan | Hasil nyata | Lapisan yang menangkap |
|----|-----------------------------|------------------|-------------|------------------------|
| 1 | Arthur / WARRIOR / 10 | Kartu Arthur muncul, Total 1, Rata-rata 10.0 | [isi] | — (sukses) |
| 2 | (kosong) / WARRIOR / 10 | "Nama tidak boleh kosong." | [isi] | Controller (`validateName`) |
| 3 | "   " (spasi) / MAGE / 5 | "Nama tidak boleh kosong." | [isi] | Controller (`trim` + `validateName`) |
| 4 | Robin / ARCHER / abc | "Level harus berupa angka bulat (1–99)." | [isi] | Controller (`NumberFormatException`) |
| 5 | Robin / ARCHER / (kosong) | "Level harus berupa angka bulat (1–99)." | [isi] | Controller (`NumberFormatException`) |
| 6 | Robin / ARCHER / 0 | "Level harus di antara 1 dan 99." | [isi] | Model (konstruktor `Character`) |
| 7 | Robin / ARCHER / 100 | "Level harus di antara 1 dan 99." | [isi] | Model (konstruktor `Character`) |
| 8 | Robin / ARCHER / 99 | Kartu tersimpan (batas atas valid) | [isi] | — (sukses) |
| 9 | Merlin / (tidak dipilih) / 20 | "Tipe karakter wajib dipilih." | [isi] | Model (konstruktor `Character`) |
| 10 | Arthur / MAGE / 5 (setelah no. 1) | "Nama "Arthur" sudah dipakai." | [isi] | Controller via Model (`isNameTaken`) |
| 11 | " arthur " / MAGE / 5 (kasus sendiri) | Ditolak sebagai duplikat | [isi] | Model (`isNameTaken`) |
| 12 | Isi form lalu klik Reset (kasus sendiri) | Input dan pesan kosong, daftar tetap | [isi] | Controller (`handleReset`) |

Catatan bila hasil nyata berbeda dari harapan: [isi, beserta perbaikannya]

## Kompromi Sementara
Pada sprint ini style kartu dan header masih ditulis langsung lewat `setStyle()` di controller dan atribut `style` di FXML, sehingga urusan tampilan bercampur dengan kode. Controller juga memanggil `CharacterManager` secara langsung dan harus memanggil `refreshList()` sendiri setiap kali data berubah. Kami memilih cara ini agar migrasi ke JavaFX selesai dulu tanpa mengubah Model. Style akan dipindah ke berkas CSS di TP22, dan pembaruan tampilan otomatis akan dirapikan dengan event handling di Pertemuan 9.

## Kolaborasi Git
- Merge strategy: Merge commit (agar commit tiap anggota tetap terlihat di riwayat main)
- Review: Model direview Controller, View direview Model, Controller direview View
- Pull Request yang sudah merged:
  - [PR #1 judul](url)
  - [PR #2 judul](url)
  - [PR #3 judul](url)
  - [PR #4 judul](url)
  - [PR #5 judul](url)
  - [PR #6 judul](url)
- Tag: [v0.7](https://github.com/algavanchany-png/CHARACTER-MANAGER-FX01/releases/tag/v0.7)

## Pembagian Kerja
Kelompok terdiri dari 3 orang, sehingga tidak ada perangkapan peran. Setiap anggota hanya mengubah berkas milik perannya, dan saran untuk berkas peran lain disampaikan sebagai komentar di Pull Request.

## Analisis Individu (Google Docs, Bagian E di AP22)
- Alga Vancany Yunita Purba (Controller Manager): [link]
- Arini Balqis (Model Manager): [link]
- Mutiara Fitri Salbilla Harahap (View Manager): [link]