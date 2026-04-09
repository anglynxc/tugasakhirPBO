package com.mycompany.ta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

interface MBTIInterface { 
    String getMBTIResult();
}

abstract class MBTIResult { 
    protected String mbtiType;
    public abstract String generateExplanation();
    public abstract String getMBTIResult();
}

class FinalMBTIResult extends MBTIResult implements MBTIInterface {
    public FinalMBTIResult(String mbti) {
        this.mbtiType = mbti;
    }

    @Override
    public String getMBTIResult() {
        return mbtiType;
    }

    @Override
    public String generateExplanation() {
        return "Tipe MBTI Anda adalah " + mbtiType + ".";
    }
}

class User {
    private String nama;
    private String gender;
    private int umur;

    public User(String nama, String gender, int umur) {
        this.nama = nama;
        this.gender = gender;
        this.umur = umur;
    }

    public String getNama() { return nama; }
    public String getGender() { return gender; }
    public int getUmur() { return umur; }
}

class Question {
    private String text;
    private char dimension;

    public Question(String text, char dimension) {
        this.text = text;
        this.dimension = dimension;
    }

    public String getText() { return text; }
    public char getDimension() { return dimension; }
}

class TestProcessor {
    private int scoreE = 0, scoreI = 0, scoreS = 0, scoreN = 0, scoreT = 0, scoreF = 0, scoreJ = 0, scoreP = 0;

    public void process(char dim, boolean isYes) {
        if (isYes) {
            switch (dim) {
                case 'E' -> scoreE++;
                case 'I' -> scoreI++;
                case 'S' -> scoreS++;
                case 'N' -> scoreN++;
                case 'T' -> scoreT++;
                case 'F' -> scoreF++;
                case 'J' -> scoreJ++;
                case 'P' -> scoreP++;
            }
        } else {
            switch (dim) {
                case 'E' -> scoreI++;
                case 'I' -> scoreE++;
                case 'S' -> scoreN++;
                case 'N' -> scoreS++;
                case 'T' -> scoreF++;
                case 'F' -> scoreT++;
                case 'J' -> scoreP++;
                case 'P' -> scoreJ++;
            }
        }
    }

    public String calculateMBTI() {
        return "" + ((scoreE >= scoreI) ? "E" : "I") +
                     ((scoreS >= scoreN) ? "S" : "N") +
                     ((scoreT >= scoreF) ? "T" : "F") +
                     ((scoreJ >= scoreP) ? "J" : "P");
    }

    public void resetScores() {
        scoreE = scoreI = scoreS = scoreN = scoreT = scoreF = scoreJ = scoreP = 0;
    }
}

class BackgroundPanel extends JPanel {
    private Image backgroundImage;

    public BackgroundPanel(String imagePath) {
        try {
            backgroundImage = new ImageIcon(imagePath).getImage();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gambar tidak ditemukan: " + imagePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}

public class MBTIApp extends JFrame { //Inheritance - Modul 5
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User user;
    private int currentQuestion = 0;
    private JPanel questionWrapper;
    private JLabel questionLabel;
    private JButton btnIya, btnTidak;
    private JLabel labelNama, labelJenisKelamin, labelUmur, labelMBTI, labelTanggal, labelGambarMBTI;

    private DefaultListModel<String> archiveModel = new DefaultListModel<>();
    private JTable resultTable;
    private DefaultTableModel tableModel;

    private Question[] questions = {
        new Question("Saya mendapatkan energi dari berinteraksi dengan banyak orang", 'E'),
        new Question("Saya lebih memilih menghabiskan waktu sendiri untuk merasa segar kembali", 'I'),
        new Question("Saya senang menjadi pusat perhatian di kelompok sosial", 'E'),
        new Question("Saya lebih suka mendengarkan daripada berbicara dalam diskusi", 'I'),
        new Question("Saya menikmati kegiatan sosial dengan banyak orang", 'E'),
        new Question("Saya lebih suka bekerja sendiri daripada berkelompok", 'I'),
        new Question("Saya lebih mempercayai pengalaman langsung daripada teori", 'S'),
        new Question("Saya tertarik dengan ide-ide abstrak dan konsep baru", 'N'),
        new Question("Saya fokus pada kenyataan dan hal-hal konkret", 'S'),
        new Question("Saya sering berpikir tentang masa depan dan kemungkinan yang belum terjadi", 'N'),
        new Question("Saya lebih memperhatikan detail daripada gambaran besar", 'S'),
        new Question("Saya sering memikirkan ide dan konsep yang tidak biasa", 'N'),
        new Question("Saya cenderung membuat keputusan berdasarkan logika dan fakta", 'T'),
        new Question("Perasaan dan nilai pribadi mempengaruhi keputusan saya", 'F'),
        new Question("Saya membuat keputusan terutama berdasarkan analisis objektif", 'T'),
        new Question("Saya mengambil keputusan dengan mempertimbangkan perasaan orang lain", 'F'),
        new Question("Saya menilai situasi secara logis daripada emosional", 'T'),
        new Question("Saya merasa terganggu jika ada konflik dalam hubungan", 'F'),
        new Question("Saya merasa nyaman dengan rencana dan struktur yang jelas", 'J'),
        new Question("Saya lebih spontan dan fleksibel dalam menghadapi situasi", 'P'),
        new Question("Saya suka memiliki jadwal dan perencanaan yang tetap", 'J'),
        new Question("Saya lebih nyaman dengan situasi yang tidak pasti dan berubah-ubah", 'P'),
        new Question("Saya suka menyelesaikan tugas jauh sebelum tenggat waktu", 'J'),
        new Question("Saya sering menunda pekerjaan hingga mendekati tenggat waktu", 'P')
    };

    private TestProcessor processor = new TestProcessor();

    public MBTIApp() {
        setTitle("Aplikasi Tes MBTI");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createTipeMBTIPanel(), "Tipe MBTI");
        mainPanel.add(createMenuPanel(), "Menu");
        mainPanel.add(createProfilPanel(), "Profil");
        mainPanel.add(createTesPanel(), "Tes");
        mainPanel.add(createHasilPanel(), "Hasil");
        mainPanel.add(createArsipPanel(), "Arsip");

        add(mainPanel);

        // Ganti tampilan awal ke menu
        cardLayout.show(mainPanel, "Menu");

        setVisible(true);
    }

    private JPanel createTipeMBTIPanel() {
        BackgroundPanel bgpanel = new BackgroundPanel("background/tipe_mbti.jpg");
        bgpanel.setLayout(new BorderLayout());

        JLabel title = new JLabel("Kenali 16 Tipe MBTI", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        bgpanel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(4, 4, 50, 10));
        grid.setOpaque(false); // agar background tembus
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        grid.setPreferredSize(new Dimension(600, 600));

        String[] types = {
            "INTJ", "INTP", "ENTJ", "ENTP",
            "INFJ", "INFP", "ENFJ", "ENFP",
            "ISTJ", "ISFJ", "ESTJ", "ESFJ",
            "ISTP", "ISFP", "ESTP", "ESFP"
        };
        
        String[] descriptions = {
            "INTJ atau The Mastermind.\nAdalah seorang Visioner, analitis, dan mandiri.\nAhli dalam perencanaan dan strategi.",
            "INTP atau The Thinker.\nAdalah seorang Analitis, logis, dan mandiri.\nAhli dalam memahami teori dan konsep mendalam.",
            "ENTJ atau The Commander.\nAdalah seorang Ambisius, logis, dan terorganisir.\nAhli dalam kepemimpinan dan pengambilan keputusan strategis.",
            "ENTP atau The Visionary.\nAdalah seorang Inovatif, cepat berpikir, dan suka debat.\nAhli dalam mengeksplorasi ide-ide baru dan kreatif.",
            "INFJ atau The Advocate.\nAdalah seorang Idealis, introspektif, dan visioner.\nAhli dalam merancang solusi jangka panjang untuk membantu orang lain.",
            "INFP atau The Mediator.\nAdalah seorang Idealistik, introspektif, dan empatik.\nAhli dalam memahami nilai-nilai pribadi dan makna hidup.",
            "ENFJ atau The Protagonist.\nAdalah seorang Karismatik, empatik, dan berjiwa pemimpin.\nAhli dalam menginspirasi dan memotivasi orang lain.",
            "ENFP atau The Campaigner.\nAdalah seorang Kreatif, antusias, dan komunikatif.\nAhli dalam menjalin hubungan sosial dan mengeksplorasi kemungkinan.",
            "ISTJ atau The Inspector.\nAdalah seorang Serius, logis, dan bertanggung jawab.\nAhli dalam mengikuti struktur dan menjalankan aturan dengan konsisten.",
            "ISFJ atau The Protector.\nAdalah seorang Pendiam, setia, dan teliti.\nAhli dalam memberikan dukungan praktis dengan penuh perhatian.",
            "ESTJ atau The Executive.\nAdalah seorang Tegas, logis, dan suka mengatur.\nAhli dalam menciptakan sistem yang efisien dan terstruktur.",
            "ESFJ atau The Consul.\nAdalah seorang Ramah, peduli, dan suka membantu.\nAhli dalam menjaga keharmonisan sosial dan relasi interpersonal.",
            "ISTP atau The Crafter.\nAdalah seorang Praktis, logis, dan mandiri.\nAhli dalam memecahkan masalah teknis secara efisien.",
            "ISFP atau The Artist.\nAdalah seorang Tenang, sensitif, dan empatik.\nAhli dalam mengekspresikan diri melalui keindahan dan seni.",
            "ESTP atau The Dynamo.\nAdalah seorang Enerjik, praktis, dan cepat bertindak.\nAhli dalam menghadapi tantangan secara langsung dan spontan.",
            "ESFP atau The Entertainer.\nAdalah seorang Ramah, spontan, dan suka kesenangan.\nAhli dalam menghibur dan menciptakan suasana menyenangkan."
        };

        for (int i = 0; i < types.length; i++) {
            String type = types[i];
            String description = descriptions[i];

            JPanel tipePanel = new JPanel(new BorderLayout());
            tipePanel.setOpaque(false);
            tipePanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            JLabel iconLabel = new JLabel();
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            ImageIcon icon = new ImageIcon("icons/" + type + ".png");
            if (icon.getImage() != null) {
                Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                iconLabel.setIcon(new ImageIcon(img));
            }

            JLabel label = new JLabel(type, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setForeground(Color.WHITE);

            tipePanel.add(iconLabel, BorderLayout.CENTER);
            tipePanel.add(label, BorderLayout.SOUTH);
            tipePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // gunakan description dari array descriptions
            tipePanel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    JOptionPane.showMessageDialog(bgpanel, description, type, JOptionPane.INFORMATION_MESSAGE);
                }
            });

            grid.add(tipePanel);
        }

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.setOpaque(false);
        centerWrapper.add(grid);

        JButton btnLanjut = new JButton("LANJUT KE MENU UTAMA");
        btnLanjut.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));

        bgpanel.add(centerWrapper, BorderLayout.CENTER);
        bgpanel.add(btnLanjut, BorderLayout.SOUTH);

        return bgpanel;
    }


    private JPanel createMenuPanel() {
        BackgroundPanel panel = new BackgroundPanel("background/menu_mbti.jpg");
        panel.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(150, 150, 100, 200));

        JLabel title = new JLabel("\"MBTI Explorer\"");
        title.setFont(new Font("Chill Chirp", Font.BOLD, 35));
        title.setForeground(Color.WHITE);

        // Buat tombol seperti biasa
        JButton btnProfil = new JButton("Mulai Tes");
        JButton btnHasil = new JButton("Arsip");
        JButton btnTipe = new JButton("Tipe MBTI");

        Dimension buttonSize = new Dimension(200, 60);
        Font buttonFont = new Font("Chill Chirp", Font.BOLD, 25);

        btnProfil.setMaximumSize(buttonSize);
        btnHasil.setMaximumSize(buttonSize);
        btnProfil.setFont(buttonFont);
        btnHasil.setFont(buttonFont);
        btnTipe.setMaximumSize(buttonSize);
        btnTipe.setFont(buttonFont);

        Color menumbti = Color.decode("#800a50");
        btnProfil.setBackground(menumbti);
        btnProfil.setForeground(Color.WHITE);
        btnProfil.setOpaque(true);
        btnProfil.setBorderPainted(false);
        btnProfil.setFocusPainted(false);             // Hilangkan garis fokus (biasanya putih saat diklik)
        btnProfil.setContentAreaFilled(true);         // Tetap tampilkan background custom
        btnProfil.setBorder(BorderFactory.createEmptyBorder()); // Hapus border sepenuhnya


        btnHasil.setBackground(menumbti);
        btnHasil.setForeground(Color.WHITE);
        btnHasil.setOpaque(true);
        btnHasil.setBorderPainted(false);

        btnTipe.setBackground(menumbti);
        btnTipe.setForeground(Color.WHITE);
        btnTipe.setOpaque(true);
        btnTipe.setBorderPainted(false);
        
        // Event listener
        btnProfil.addActionListener(e -> cardLayout.show(mainPanel, "Profil"));
        btnHasil.addActionListener(e -> cardLayout.show(mainPanel, "Arsip"));
        btnTipe.addActionListener(e -> cardLayout.show(mainPanel, "Tipe MBTI"));

        // Center alignment
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnProfil.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHasil.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnTipe.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Susun komponen
        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(title);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(btnProfil);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(btnHasil);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(btnTipe);
        contentPanel.add(Box.createVerticalGlue());

        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createProfilPanel() {
        BackgroundPanel panel = new BackgroundPanel("background/profil_mbti.jpg");
        panel.setLayout(new GridBagLayout());

        Font titleFont = new Font("Arial", Font.BOLD, 36);
        Font labelFont = new Font("Arial", Font.BOLD, 20);
        Font radioFont = new Font("Arial", Font.BOLD, 18);
        Font buttonFont = new Font("Arial", Font.BOLD, 20);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JLabel title = new JLabel("PROFIL", SwingConstants.CENTER);
        title.setFont(titleFont);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setForeground(Color.WHITE);
        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(15));

        JLabel lblNama = new JLabel("NAMA:");
        lblNama.setFont(labelFont);
        lblNama.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNama.setForeground(Color.WHITE);

        JTextField tfNama = new JTextField();
        tfNama.setMaximumSize(new Dimension(350, 35));
        tfNama.setFont(labelFont);
        tfNama.setAlignmentX(Component.CENTER_ALIGNMENT);

        tfNama.setBackground(Color.decode("#F0F0F0")); // Latar belakang ungu muda
        tfNama.setForeground(Color.BLACK); // Warna teks ungu tua
        centerPanel.add(lblNama);
        centerPanel.add(tfNama);
        centerPanel.add(Box.createVerticalStrut(10));

        JLabel lblGender = new JLabel("JENIS KELAMIN:");
        lblGender.setFont(labelFont);
        lblGender.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblGender.setForeground(Color.WHITE);
        centerPanel.add(lblGender);

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        genderPanel.setOpaque(false);

        JRadioButton rbLaki = new JRadioButton("Laki-laki");
        JRadioButton rbPerempuan = new JRadioButton("Perempuan");

        rbLaki.setFont(radioFont);
        rbPerempuan.setFont(radioFont);
        rbLaki.setOpaque(false);
        rbPerempuan.setOpaque(false);
        rbLaki.setForeground(Color.WHITE);
        rbPerempuan.setForeground(Color.WHITE);

        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(rbLaki);
        genderGroup.add(rbPerempuan);
        genderPanel.add(rbLaki);
        genderPanel.add(rbPerempuan);
        centerPanel.add(genderPanel);
        centerPanel.add(Box.createVerticalStrut(10));

        JLabel lblUmur = new JLabel("UMUR:");
        lblUmur.setFont(labelFont);
        lblUmur.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUmur.setForeground(Color.WHITE);

        JTextField tfUmur = new JTextField();
        tfUmur.setMaximumSize(new Dimension(150, 35));
        tfUmur.setFont(labelFont);
        tfUmur.setAlignmentX(Component.CENTER_ALIGNMENT);

        tfUmur.setBackground(Color.decode("#F0F0F0")); // Sama seperti tfNama
        tfUmur.setForeground(Color.BLACK);
        centerPanel.add(lblUmur);
        centerPanel.add(tfUmur);
        centerPanel.add(Box.createVerticalStrut(15));

        JButton btnSelesai = new JButton("SELESAI");
        btnSelesai.setFont(buttonFont);
        btnSelesai.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Atur warna tombol
        Color warnaTombol = Color.decode("#800a50");
        btnSelesai.setBackground(warnaTombol);
        btnSelesai.setForeground(Color.WHITE);
        btnSelesai.setOpaque(true);
        btnSelesai.setBorderPainted(false);

        btnSelesai.addActionListener(e -> {
            try {
                String namaInput = tfNama.getText();
                String genderInput = rbLaki.isSelected() ? "Laki-laki" : rbPerempuan.isSelected() ? "Perempuan" : "";
                int umurInput = Integer.parseInt(tfUmur.getText());
                user = new User(namaInput, genderInput, umurInput);
                processor.resetScores();
                resetTes();
                cardLayout.show(mainPanel, "Tes");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Masukkan data yang valid!", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        centerPanel.add(btnSelesai);

        panel.add(centerPanel);
        return panel;
    }
    

    private JPanel createTesPanel() {
        BackgroundPanel panel = new BackgroundPanel("background/tes_mbti.jpg");
        panel.setLayout(new BorderLayout());

        // ====== PANEL TENGAH UNTUK ISI UTAMA ======
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        centerPanel.add(Box.createVerticalStrut(160));

        // ====== JUDUL ======
        JLabel title = new JLabel("TES MBTI", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(Box.createVerticalStrut(40)); // Jarak atas
        centerPanel.add(title);

        // ====== LABEL PERTANYAAN ======
        JPanel questionPanel = new JPanel();
        questionPanel.setBackground(new Color(255, 255, 255, 220)); // Semi transparan
        questionPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        questionPanel.setLayout(new BorderLayout());
        questionPanel.setPreferredSize(new Dimension(700, 100));
        questionPanel.setMaximumSize(new Dimension(700, 100));

        questionLabel = new JLabel(questions[currentQuestion].getText(), SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        questionPanel.add(questionLabel, BorderLayout.CENTER);

        questionWrapper = new JPanel();
        questionWrapper.setOpaque(false);
        questionWrapper.setLayout(new BoxLayout(questionWrapper, BoxLayout.Y_AXIS));
        questionWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        questionWrapper.add(Box.createVerticalStrut(30));
        questionWrapper.add(questionPanel);
        questionWrapper.add(Box.createVerticalStrut(20));

        centerPanel.add(questionWrapper);

        // ====== PANEL TOMBOL JAWABAN ======
        JPanel answerBtnPanel = new JPanel();
        answerBtnPanel.setOpaque(false);
        answerBtnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));

        btnIya = new JButton("IYA");
        btnTidak = new JButton("TIDAK");
        btnIya.setPreferredSize(new Dimension(100, 40));
        btnTidak.setPreferredSize(new Dimension(100, 40));

        btnIya.addActionListener(e -> processAnswer(true));
        btnTidak.addActionListener(e -> processAnswer(false));

        answerBtnPanel.add(btnIya);
        answerBtnPanel.add(btnTidak);
        centerPanel.add(answerBtnPanel);

        panel.add(centerPanel, BorderLayout.CENTER); // Semua isi utama ke tengah

        // ====== PANEL NAVIGASI (KIRI KANAN BAWAH) ======
        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setOpaque(false);
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(navPanel, BorderLayout.SOUTH); // Navigasi di bawah

        return panel;
    }
    
    private void clearQuestionPanel() {
        questionWrapper.removeAll();

        JPanel questionPanel = new JPanel();
        questionPanel.setBackground(new Color(255, 255, 255, 220));
        questionPanel.setLayout(new BorderLayout());
        questionPanel.setPreferredSize(new Dimension(700, 100));
        questionPanel.setMaximumSize(new Dimension(700, 100));

        questionLabel = new JLabel(questions[currentQuestion].getText(), SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        questionPanel.add(questionLabel, BorderLayout.CENTER);

        questionWrapper.add(Box.createVerticalStrut(30));
        questionWrapper.add(questionPanel);
        questionWrapper.add(Box.createVerticalStrut(20));

        questionWrapper.revalidate();
        questionWrapper.repaint();
    }

    
    private JPanel createHasilPanel() {
        BackgroundPanel panel = new BackgroundPanel("background/hasil_mbti.jpg");
        panel.setLayout(new BorderLayout());

        JLabel title = new JLabel("HASIL TES", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(100, 0, 40, 0));
        panel.add(title, BorderLayout.NORTH);

        // Panel hasil (yang isinya label-label)
        JPanel hasilPanel = new JPanel();
        hasilPanel.setLayout(new BoxLayout(hasilPanel, BoxLayout.Y_AXIS));
        hasilPanel.setOpaque(false);
        hasilPanel.setBorder(BorderFactory.createEmptyBorder(0, 100, 0, 100));

        // icon gambar hasil
        labelGambarMBTI = new JLabel();
        labelGambarMBTI.setAlignmentX(Component.CENTER_ALIGNMENT);
        hasilPanel.add(labelGambarMBTI);
        hasilPanel.add(Box.createVerticalStrut(20));  // Jarak antara gambar dan Nama

        labelNama = createResultLabel("Nama: ");
        labelJenisKelamin = createResultLabel("Jenis Kelamin: ");
        labelUmur = createResultLabel("Umur: ");
        labelMBTI = createResultLabel("MBTI: ");
        labelTanggal = createResultLabel("Tanggal: ");

        labelNama.setAlignmentX(Component.CENTER_ALIGNMENT);
        hasilPanel.add(labelNama);
        hasilPanel.add(Box.createVerticalStrut(10));

        labelJenisKelamin.setAlignmentX(Component.CENTER_ALIGNMENT);
        hasilPanel.add(labelJenisKelamin);
        hasilPanel.add(Box.createVerticalStrut(10));

        labelUmur.setAlignmentX(Component.CENTER_ALIGNMENT);
        hasilPanel.add(labelUmur);
        hasilPanel.add(Box.createVerticalStrut(10));

        labelMBTI.setAlignmentX(Component.CENTER_ALIGNMENT);
        hasilPanel.add(labelMBTI);
        hasilPanel.add(Box.createVerticalStrut(10));

        labelTanggal.setAlignmentX(Component.CENTER_ALIGNMENT);
        hasilPanel.add(labelTanggal);

        // Panel pembungkus agar hasilPanel benar-benar di tengah (vertikal & horizontal)
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(hasilPanel); // secara default GridBagLayout center komponen

        panel.add(centerWrapper, BorderLayout.CENTER);

        // ===== Tombol ke Arsip =====
        JButton btnLanjut = new JButton("LIHAT ARSIP");
        btnLanjut.setFont(new Font("Arial", Font.PLAIN, 14));
        btnLanjut.setPreferredSize(new Dimension(140, 35));
        btnLanjut.addActionListener(e -> {
            loadArsipData();
            cardLayout.show(mainPanel, "Arsip");
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnLanjut);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
    
    private JLabel createResultLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JPanel createArsipPanel() {
        // Panel utama dengan background gambar
        BackgroundPanel panel = new BackgroundPanel("background/hasil_mbti.jpg");
        panel.setLayout(new BorderLayout());

        // Judul arsip
        JLabel title = new JLabel("ARSIP", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(100, 0, 40, 0));
        panel.add(title, BorderLayout.NORTH);

        // JList untuk daftar arsip
        JList<String> arsipList = new JList<>(archiveModel);
        arsipList.setFont(new Font("Arial", Font.BOLD, 16));
        arsipList.setForeground(Color.WHITE);
        arsipList.setOpaque(false);
        arsipList.setBackground(new Color(0, 0, 0, 0)); // Transparan

        // Renderer untuk memusatkan teks dalam JList
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setForeground(Color.WHITE);
                label.setOpaque(false); // agar transparan
                return label;
            }
        };
        arsipList.setCellRenderer(renderer);

        // ScrollPane untuk JList
        JScrollPane scrollPane = new JScrollPane(arsipList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        panel.add(scrollPane, BorderLayout.CENTER);

        // Tombol kembali
        JButton btnKembali = new JButton("KEMBALI KE MENU");
        btnKembali.setFont(new Font("Arial", Font.PLAIN, 14));
        btnKembali.setPreferredSize(new Dimension(160, 35));
        btnKembali.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));

        // Panel untuk tombol
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnKembali);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
    
    private void loadArsipData() {
        // Kosongkan list model sebelumnya
        archiveModel.clear();

        // Koneksi ke database
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/mbti_java", "root", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT nama, jk, umur, mbti, tanggal FROM hasil_mbti")) {

            // Loop melalui hasil query dan tambahkan ke model list
            while (rs.next()) {
                String nama = rs.getString("nama");
                String jk = rs.getString("jk");
                int umur = rs.getInt("umur");
                String mbti = rs.getString("mbti");
                String tanggal = rs.getString("tanggal");

                // Format string untuk ditampilkan di JList
                String record = String.format("%s | %s | %d | %s | %s", nama, jk, umur, mbti, tanggal);

                // Tambahkan record ke DefaultListModel
                archiveModel.addElement(record);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengambil data dari database!", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processAnswer(boolean isYes) {
        char dim = questions[currentQuestion].getDimension();
        processor.process(dim, isYes);
        currentQuestion++;
        if (currentQuestion < questions.length) {
            clearQuestionPanel();
        } else {
            showResult();
        }
    }

    private void showResult() {
        String mbti = processor.calculateMBTI();
        MBTIResult result = new FinalMBTIResult(mbti);
        String tanggal = java.time.LocalDate.now().toString();

        // Update label hasil di panel hasil
        labelNama.setText("Nama: " + user.getNama());
        labelJenisKelamin.setText("Jenis Kelamin: " + user.getGender());
        labelUmur.setText("Umur: " + user.getUmur());
        labelMBTI.setText("MBTI: " + result.getMBTIResult());
        labelTanggal.setText("Tanggal: " + tanggal);
        
        String path = "icons/" + mbti + ".png";
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
        labelGambarMBTI.setIcon(new ImageIcon(img));

        // Jika ingin tetap menyimpan ke arsip
        archiveModel.addElement(result.getMBTIResult() + " | " + tanggal);

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/mbti_java", "root", "");
            String sql = "INSERT INTO hasil_mbti (nama, jk, umur, mbti, tanggal) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getNama());
            stmt.setString(2, user.getGender());
            stmt.setInt(3, user.getUmur());
            stmt.setString(4, result.getMBTIResult());
            stmt.setString(5, tanggal);
            stmt.executeUpdate();
            stmt.close();
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database!", "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        
        // Tampilkan panel hasil
        cardLayout.show(mainPanel, "Hasil");
    }

    private void resetTes() {
        currentQuestion = 0;
        questionLabel.setText(questions[0].getText());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MBTIApp::new);
    }
}