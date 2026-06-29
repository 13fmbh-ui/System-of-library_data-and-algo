import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.time.LocalDate;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*; 
// ╔══════════════════════════════════════════════════════════════════╗
// ║          LIBRARY CINEMATIC GUI - DARK GLASSMORPHISM              ║
// ║    AVL Tree + Max-Heap Visualizer | Student & Admin Dashboards   ║
// ╚══════════════════════════════════════════════════════════════════╝
public class LibraryGUI {
 
    // ═══════════════════════════════════════════
    //           🎨 GLOBAL COLOR PALETTE
    // ═══════════════════════════════════════════
    static final Color BG_DEEP      = new Color(0x0D0D1A);
    static final Color BG_CARD      = new Color(0x13132B);
    static final Color BG_PANEL     = new Color(0x1A1A35);
    static final Color ACCENT_BLUE  = new Color(0x4F8EF7);
    static final Color ACCENT_PURPLE= new Color(0x9B59F7);
    static final Color ACCENT_GREEN = new Color(0x43E97B);
    static final Color ACCENT_RED   = new Color(0xFF4757);
    static final Color ACCENT_GOLD  = new Color(0xFFD700);
    static final Color TEXT_PRIMARY = new Color(0xF0F0FF);
    static final Color TEXT_MUTED   = new Color(0x8888AA);
    static final Color TEXT_DIM     = new Color(0x5555777);
    static final Color BORDER_COLOR = new Color(0x2A2A50);
    static final Color NODE_BOOK    = new Color(0x4F8EF7);
    static final Color NODE_HEAP    = new Color(0xFF4757);
    static final Color NODE_STROKE  = new Color(0x89B4FA);
    static final Color SIDEBAR_BG   = new Color(0x0A0A20);
    static final Color GRAD_START   = new Color(0x4F8EF7);
    static final Color GRAD_END     = new Color(0x9B59F7);
 
    // ═══════════════════════════════════════════
    //              🏛️ APP STATE
    // ═══════════════════════════════════════════
    static systemOfLibrary librarySystem = new systemOfLibrary();
    static String loggedRole   = "";
    static Member loggedMember = null;
 
    // ── Per-user persistent state (survives screen switching) ──
    // Key = member ID (or "admin" for admin). Stores avatar image per user.
    static HashMap<String, BufferedImage> avatarStore   = new HashMap<>();
    // Stores password per student (set on first login)
    static HashMap<Integer, String>       passwordStore = new HashMap<>();
    // Registry of all members ever created (so student data persists)
    static HashMap<Integer, Member>       memberRegistry = new HashMap<>();
    // Notifications inbox per student: key = studentId, value = list of messages
    static HashMap<Integer, ArrayList<String>> notificationsStore = new HashMap<>();
 
    // Helper to push a notification to a student's inbox
    static void pushNotification(int studentId, String message) {
        notificationsStore.computeIfAbsent(studentId, k -> new ArrayList<>()).add(0, message);
    }
 
    // Icons drawn as Unicode text — works on all platforms without emoji support issues
    static final String ICO_BOOK     = "\u25A0";  // filled square → represents book
    static final String ICO_BORROW   = "\u25B6";  // play arrow → borrow
    static final String ICO_RETURN   = "\u25C0";  // left arrow → return
    static final String ICO_BELL     = "\u25CF";  // circle → notification bell
    static final String ICO_PROFILE  = "\u25C6";  // diamond → profile
    static final String ICO_CHART    = "\u25A3";  // square with inner → chart
    static final String ICO_TREE     = "\u25B3";  // triangle → tree
    static final String ICO_GEAR     = "\u25A1";  // hollow square → settings
    static final String ICO_QUEUE    = "\u25C7";  // diamond hollow → queue
    static final String ICO_RECORDS  = "\u25A6";  // records
    static final String ICO_LOGOUT   = "\u21AA";  // curved arrow → logout
    static final String ICO_HOME     = "\u2302";  // house symbol
 
    // Convenience helpers
    static BufferedImage getCurrentAvatar() {
        String key = loggedRole.equals("admin") ? "admin" : String.valueOf(loggedMember != null ? loggedMember.id : -1);
        return avatarStore.get(key);
    }
    static void setCurrentAvatar(BufferedImage img) {
        String key = loggedRole.equals("admin") ? "admin" : String.valueOf(loggedMember != null ? loggedMember.id : -1);
        avatarStore.put(key, img);
    }
 
    static JFrame mainFrame;
 
    public static void main(String[] args) {
        // Seed some demo data
        seedDemoData();
        SwingUtilities.invokeLater(() -> showLoginScreen());
    }
 
    // ─────────────────────────────────────────────────────────────
    //                    DEMO DATA SEEDER
    // ─────────────────────────────────────────────────────────────
    static void seedDemoData() {
        Author a1 = new Author("Ahmad Khaled", 0);
        Author a2 = new Author("Sara Williams", 0);
        Author a3 = new Author("Omar Fayed", 0);
        Author a4 = new Author("Lina Hassan", 0);
        librarySystem.bookTree.insertBook(new Book(101, "Java Programming",    a1, 400, 5,  "2024"));
        librarySystem.bookTree.insertBook(new Book(102, "Data Structures",     a2, 550, 3,  "2025"));
        librarySystem.bookTree.insertBook(new Book(103, "Algorithms Design",   a3, 620, 0,  "2023"));
        librarySystem.bookTree.insertBook(new Book(104, "Operating Systems",   a4, 480, 2,  "2022"));
        librarySystem.bookTree.insertBook(new Book(105, "Computer Networks",   a1, 390, 4,  "2024"));
        librarySystem.bookTree.insertBook(new Book(106, "Machine Learning",    a2, 700, 1,  "2025"));
        librarySystem.bookTree.insertBook(new Book(107, "Database Systems",    a3, 510, 2,  "2023"));
        // Demo borrow
        Member s1 = new Member(1001, "Mohammed Hamza", 4, "active", 21, "Syrian");
        Member s2 = new Member(1002, "Sara Ali",        2, "active", 20, "Jordanian");
        memberRegistry.put(s1.id, s1);
        memberRegistry.put(s2.id, s2);
        // Default passwords for demo students (ID as password)
        passwordStore.put(s1.id, "1001");
        passwordStore.put(s2.id, "1002");
        librarySystem.borrowBook(s1, 101, false);
        librarySystem.borrowBook(s1, 102, false);
        librarySystem.borrowBook(s2, 103, true);  // goes to waiting queue
    }
 
    // ═══════════════════════════════════════════════════════════════
    // ██████████████████   LOGIN SCREEN   ███████████████████████████
    // ═══════════════════════════════════════════════════════════════
    static void showLoginScreen() {
        if (mainFrame != null) mainFrame.dispose();
        mainFrame = new JFrame("📚 Digital Library System");
        mainFrame.setUndecorated(true);
        mainFrame.setSize(900, 560);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                // Animated-looking background gradient
                GradientPaint gp = new GradientPaint(0, 0, BG_DEEP, getWidth(), getHeight(), new Color(0x0A0A25));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative glowing circles
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.setColor(ACCENT_BLUE);
                g2.fillOval(-80, -80, 400, 400);
                g2.setColor(ACCENT_PURPLE);
                g2.fillOval(getWidth()-200, getHeight()-200, 400, 400);
                g2.dispose();
            }
        };
        root.setOpaque(false);
 
        // ── LEFT BANNER ───────────────────────────────────────────
        JPanel leftPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x1A0A3E), getWidth(), getHeight(), new Color(0x0A2060));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
 
                // Glowing orbs
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2.setColor(ACCENT_BLUE);
                g2.fillOval(20, 20, 200, 200);
                g2.setColor(ACCENT_PURPLE);
                g2.fillOval(80, 250, 160, 160);
 
                // Book icon drawn programmatically
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                int bx = getWidth()/2 - 40, by = 80;
                g2.setColor(new Color(0x89B4FA));
                g2.setStroke(new BasicStroke(3));
                g2.fillRoundRect(bx, by, 80, 100, 8, 8);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(bx+8, by+8, 64, 84, 4, 4);
                g2.setColor(new Color(0x89B4FA));
                for (int i = 0; i < 5; i++) g2.drawLine(bx+16, by+20+i*14, bx+64, by+20+i*14);
 
                // Title text
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                drawCenteredString(g2, "Digital Library", getWidth(), 220);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 30));
                drawCenteredString(g2, "System", getWidth(), 255);
 
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                drawCenteredString(g2, "AVL Tree · Priority Queue · Analytics", getWidth(), 285);
 
                // Decorative line
                g2.setColor(ACCENT_BLUE);
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(40, 305, getWidth()-40, 305);
 
                // Version tag
                g2.setColor(TEXT_DIM);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                drawCenteredString(g2, "v2.0 · Data Structures Project", getWidth(), 330);
 
                g2.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(340, 560));
        leftPanel.setOpaque(false);
 
        // ── RIGHT LOGIN FORM ──────────────────────────────────────
        JPanel rightPanel = new JPanel(null);
        rightPanel.setOpaque(false);
 
        // Title
        JLabel title = createLabel("Welcome Back", 24, Font.BOLD, TEXT_PRIMARY);
        title.setBounds(60, 60, 280, 35);
        JLabel sub = createLabel("Sign in to your account", 13, Font.PLAIN, TEXT_MUTED);
        sub.setBounds(60, 98, 280, 20);
 
        // Role buttons
        JLabel roleLabel = createLabel("Select Role:", 12, Font.PLAIN, TEXT_MUTED);
        roleLabel.setBounds(60, 138, 280, 18);
 
        final String[] selectedRole = {"student"};
 
        GlowButton btnStudent = new GlowButton("👤  Student", ACCENT_BLUE);
        btnStudent.setBounds(60, 160, 120, 38);
        GlowButton btnAdmin = new GlowButton("👑  Admin", ACCENT_PURPLE);
        btnAdmin.setBounds(195, 160, 120, 38);
 
        btnStudent.addActionListener(e -> {
            selectedRole[0] = "student";
            btnStudent.setGlowing(true);
            btnAdmin.setGlowing(false);
        });
        btnAdmin.addActionListener(e -> {
            selectedRole[0] = "admin";
            btnAdmin.setGlowing(true);
            btnStudent.setGlowing(false);
        });
        btnStudent.setGlowing(true);
 
        // ID field
        JLabel idLabel = createLabel("Student / Admin ID", 12, Font.PLAIN, TEXT_MUTED);
        idLabel.setBounds(60, 218, 280, 18);
        RoundedTextField idField = new RoundedTextField("Enter your ID...");
        idField.setBounds(60, 240, 260, 42);
 
        // Password field
        JLabel passLabel = createLabel("Password", 12, Font.PLAIN, TEXT_MUTED);
        passLabel.setBounds(60, 295, 280, 18);
        RoundedPasswordField passField = new RoundedPasswordField("Enter password...");
        passField.setBounds(60, 317, 260, 42);
        JButton eyeBtn = createEyeButton(passField);
        eyeBtn.setBounds(325, 322, 32, 32);
        rightPanel.add(eyeBtn);
 
        // Error label
        JLabel errLabel = createLabel("", 11, Font.PLAIN, ACCENT_RED);
        errLabel.setBounds(60, 365, 260, 18);
 
        // Login button
        GlowButton loginBtn = new GlowButton("🚀  SIGN IN", ACCENT_BLUE);
        loginBtn.setBounds(60, 388, 260, 46);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
 
        // Close button
        JButton closeBtn = new JButton("✕");
        closeBtn.setBounds(490, 15, 32, 32);
        closeBtn.setForeground(TEXT_MUTED);
        closeBtn.setBackground(BG_PANEL);
        closeBtn.setBorder(new RoundedBorder(8, BORDER_COLOR));
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
 
        // Window drag
        final Point[] dragOffset = {null};
        leftPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragOffset[0] = e.getPoint(); }
        });
        leftPanel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point loc = mainFrame.getLocation();
                mainFrame.setLocation(loc.x + e.getX() - dragOffset[0].x,
                                      loc.y + e.getY() - dragOffset[0].y);
            }
        });
 
        ActionListener doLogin = e -> {
            String idStr = idField.getText().trim();
            String pass  = new String(passField.getPassword()).trim();
            if (idStr.isEmpty() || pass.isEmpty()) {
                errLabel.setText("⚠ Please fill in all fields");
                return;
            }
            if (selectedRole[0].equals("admin") && idStr.equals("admin") && pass.equals("admin123")) {
                loggedRole   = "admin";
                loggedMember = new Member(9999, "Admin User", 4, "admin", 30, "N/A");
                animateFadeOut(mainFrame, () -> showAdminDashboard());
            } else if (selectedRole[0].equals("student")) {
                try {
                    int sid = Integer.parseInt(idStr);
                    // Check if student exists in registry
                    Member found = memberRegistry.get(sid);
                    if (found == null) {
                        // Brand-new student: register them, their typed password becomes permanent
                        found = new Member(sid, "Student " + sid, 1, "active", 18, "Unknown");
                        memberRegistry.put(sid, found);
                        passwordStore.put(sid, pass); // first login sets password
                    } else {
                        // Existing student: verify password
                        String storedPass = passwordStore.get(sid);
                        if (storedPass == null) {
                            passwordStore.put(sid, pass); // first time for existing seeded member
                        } else if (!storedPass.equals(pass)) {
                            errLabel.setText("⚠ Incorrect password");
                            return;
                        }
                    }
                    loggedRole   = "student";
                    loggedMember = found;
                    animateFadeOut(mainFrame, () -> showStudentDashboard());
                } catch (NumberFormatException ex) {
                    errLabel.setText("⚠ Student ID must be a number");
                }
            } else {
                errLabel.setText("⚠ Invalid credentials");
            }
        };
        loginBtn.addActionListener(doLogin);
        idField.addActionListener(doLogin);
        passField.addActionListener(doLogin);
 
        rightPanel.add(title);
        rightPanel.add(sub);
        rightPanel.add(roleLabel);
        rightPanel.add(btnStudent);
        rightPanel.add(btnAdmin);
        rightPanel.add(idLabel);
        rightPanel.add(idField);
        rightPanel.add(passLabel);
        rightPanel.add(passField);
        rightPanel.add(errLabel);
        rightPanel.add(loginBtn);
        rightPanel.add(closeBtn);
 
        // Separator line
        JPanel sep = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BORDER_COLOR);
                g2.fillRect(0, 0, 2, getHeight());
                g2.dispose();
            }
        };
        sep.setPreferredSize(new Dimension(2, 560));
        sep.setOpaque(false);
 
        root.add(leftPanel, BorderLayout.WEST);
        root.add(sep, BorderLayout.CENTER);
        root.add(rightPanel, BorderLayout.EAST);
        rightPanel.setPreferredSize(new Dimension(560, 560));
 
        mainFrame.setContentPane(root);
        mainFrame.setBackground(BG_DEEP);
        mainFrame.setVisible(true);
        animateFadeIn(mainFrame);
    }
 
    // ═══════════════════════════════════════════════════════════════
    // ████████████████   STUDENT DASHBOARD   ████████████████████████
    // ═══════════════════════════════════════════════════════════════
    static void showStudentDashboard() {
        if (mainFrame != null) mainFrame.dispose();
        mainFrame = new JFrame("📚 Library — Student Portal");
        mainFrame.setUndecorated(false);
        mainFrame.setSize(1200, 750);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.getContentPane().setBackground(BG_DEEP);
 
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DEEP);
 
        // ── TOP HEADER ─────────────────────────────────────────────
        JPanel header = createHeader(true);
        root.add(header, BorderLayout.NORTH);
 
        // ── MAIN CONTENT AREA ──────────────────────────────────────
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_DEEP);
 
        // Default view: book catalog grid
        JPanel[] currentView = { createBookCatalogPanel() };
        contentArea.add(currentView[0], BorderLayout.CENTER);
 
        // ── SIDEBAR (hidden, slides in) ────────────────────────────
        JPanel sidebarWrapper = new SlidingSidebar(true);
        sidebarWrapper.setPreferredSize(new Dimension(0, 0));
        final boolean[] sideOpen = {false};
 
        // Find hamburger button in header and wire it
        JButton hamburger = findHamburger(header);
        if (hamburger != null) {
            hamburger.addActionListener(e -> {
                sideOpen[0] = !sideOpen[0];
                if (sideOpen[0]) {
                    sidebarWrapper.setPreferredSize(new Dimension(260, 0));
                    animateSidebar(sidebarWrapper, 0, 260);
                } else {
                    animateSidebar(sidebarWrapper, 260, 0);
                }
            });
        }
 
        root.add(sidebarWrapper, BorderLayout.WEST);
        root.add(contentArea, BorderLayout.CENTER);
 
        // Sidebar menu items
        buildStudentSidebar((SlidingSidebar)sidebarWrapper, contentArea, currentView, mainFrame);
 
        // Wire search bar
        JTextField searchBar = findSearchBar(header);
        if (searchBar != null) {
            searchBar.addKeyListener(new KeyAdapter() { @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ESCAPE) { ((RoundedTextField)searchBar).clearOnFocus(); } } });
            searchBar.addActionListener(e -> {
                String query = searchBar.getText().trim();
                if (query.isEmpty()) return;
                showSearchResults(query, contentArea, currentView);
            });
        }
 
        mainFrame.setContentPane(root);
        mainFrame.setVisible(true);
        animateFadeIn(mainFrame);
    }
 
    // ═══════════════════════════════════════════════════════════════
    // ████████████████   ADMIN DASHBOARD   ██████████████████████████
    // ═══════════════════════════════════════════════════════════════
    static void showAdminDashboard() {
        if (mainFrame != null) mainFrame.dispose();
        mainFrame = new JFrame("👑 Library — Admin Control Center");
        mainFrame.setUndecorated(false);
        mainFrame.setSize(1280, 800);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.getContentPane().setBackground(BG_DEEP);
 
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DEEP);
 
        JPanel header = createHeader(false);
        root.add(header, BorderLayout.NORTH);
 
        // Admin default view: analytics dashboard
        JPanel[] currentView = { createAnalyticsDashboardPanel() };
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_DEEP);
        contentArea.add(currentView[0], BorderLayout.CENTER);
 
        JPanel sidebarWrapper = new SlidingSidebar(false);
        sidebarWrapper.setPreferredSize(new Dimension(0, 0));
        final boolean[] sideOpen = {false};
 
        JButton hamburger = findHamburger(header);
        if (hamburger != null) {
            hamburger.addActionListener(e -> {
                sideOpen[0] = !sideOpen[0];
                if (sideOpen[0]) {
                    sidebarWrapper.setPreferredSize(new Dimension(260, 0));
                    animateSidebar(sidebarWrapper, 0, 260);
                } else {
                    animateSidebar(sidebarWrapper, 260, 0);
                }
            });
        }
 
        root.add(sidebarWrapper, BorderLayout.WEST);
        root.add(contentArea, BorderLayout.CENTER);
 
        buildAdminSidebar((SlidingSidebar)sidebarWrapper, contentArea, currentView, mainFrame);
 
        JTextField searchBar = findSearchBar(header);
        if (searchBar != null) {
            searchBar.addKeyListener(new KeyAdapter() { @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ESCAPE) { ((RoundedTextField)searchBar).clearOnFocus(); } } });
            searchBar.addActionListener(e -> {
                String query = searchBar.getText().trim();
                if (!query.isEmpty()) showSearchResults(query, contentArea, currentView);
            });
        }
 
        mainFrame.setContentPane(root);
        mainFrame.setVisible(true);
        animateFadeIn(mainFrame);
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              HEADER (shared, adapts to role)
    // ═══════════════════════════════════════════════════════════════
    static JPanel createHeader(boolean isStudent) {
        JPanel header = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x0E0E25), getWidth(), 0, new Color(0x141430));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER_COLOR);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 72));
        header.setOpaque(false);
 
        // Hamburger ☰
        JButton hamburger = new JButton("☰") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(0x2A2A55));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                              (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        hamburger.setName("hamburger");
        hamburger.setBounds(16, 18, 40, 36);
        hamburger.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hamburger.setForeground(TEXT_PRIMARY);
        hamburger.setContentAreaFilled(false);
        hamburger.setBorderPainted(false);
        hamburger.setFocusPainted(false);
        hamburger.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
 
        // Logo / App name
        JLabel logo = createLabel("📚 LibraryOS", 16, Font.BOLD, ACCENT_BLUE);
        logo.setBounds(70, 22, 180, 30);
 
        // Search bar
        RoundedTextField searchBar = new RoundedTextField("🔍  Search by title or ISBN...");
        searchBar.setName("searchbar");
        searchBar.setBounds(250, 18, 420, 36);
        searchBar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
 
        // Avatar circle
        AvatarPanel avatar = new AvatarPanel(loggedMember != null ? loggedMember.name : "?");
        avatar.setBounds(0, 0, 44, 44); // position set below
 
        JLabel nameLabel = createLabel(loggedMember != null ? loggedMember.name : "Guest", 13, Font.BOLD, TEXT_PRIMARY);
        JLabel roleTag   = createLabel(isStudent ? "Student" : "Admin", 11, Font.PLAIN, isStudent ? ACCENT_GREEN : ACCENT_GOLD);
 
        // Logout (avatars stay saved per-user in avatarStore)
        GlowButton logoutBtn = new GlowButton("Logout", ACCENT_RED);
        logoutBtn.addActionListener(e -> {
            loggedMember = null;
            loggedRole   = "";
            animateFadeOut(mainFrame, () -> showLoginScreen());
        });
 
        // Layout using addComponentListener for dynamic positioning
        header.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                int w = header.getWidth();
                logoutBtn.setBounds(w - 100, 18, 85, 36);
                nameLabel.setBounds(w - 250, 16, 140, 18);
                roleTag.setBounds(w - 250, 36, 140, 16);
                avatar.setBounds(w - 305, 14, 44, 44);
                searchBar.setBounds(260, 18, Math.min(480, w - 800), 36);
            }
        });
 
        // Avatar click → file chooser (per-user persistent)
        avatar.setImage(getCurrentAvatar()); // load saved avatar for this user
        avatar.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg","jpeg","png","gif"));
                if (chooser.showOpenDialog(mainFrame) == JFileChooser.APPROVE_OPTION) {
                    try {
                        BufferedImage img = ImageIO.read(chooser.getSelectedFile());
                        setCurrentAvatar(img);
                        avatar.setImage(img);
                        avatar.repaint();
                    } catch (Exception ex) { /* ignore */ }
                }
            }
        });
 
        header.add(hamburger);
        header.add(logo);
        header.add(searchBar);
        header.add(avatar);
        header.add(nameLabel);
        header.add(roleTag);
        header.add(logoutBtn);
 
        return header;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              📚 BOOK CATALOG PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createBookCatalogPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("📚  Library Catalog", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        // Collect all books from AVL tree
        ArrayList<Book> books = new ArrayList<>();
        collectAllBooks(librarySystem.bookTree.rootOfbook, books);
 
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        grid.setBackground(BG_DEEP);
        grid.setBorder(new EmptyBorder(8, 12, 12, 12));
 
        for (Book b : books) {
            grid.add(createBookCard(b));
        }
 
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
 
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }
 
    static JPanel createBookCard(Book b) {
        JPanel card = new JPanel(null) {
            boolean hovered = false;
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hovered ? new Color(0x1E1E45) : BG_CARD;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                Color borderC = hovered ? ACCENT_BLUE : BORDER_COLOR;
                g2.setColor(borderC);
                g2.setStroke(new BasicStroke(hovered ? 1.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                // Top color bar
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PURPLE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), 6, 4, 4);
                g2.dispose();
            }
            { // init
                setOpaque(false);
                setPreferredSize(new Dimension(210, 200));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered=true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hovered=false; repaint(); }
                });
            }
        };
        // Book icon area
        JLabel icon = new JLabel("📖", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setBounds(0, 14, 210, 44);
        card.add(icon);
 
        JLabel name = createLabel("<html><center>" + b.nameOfbook + "</center></html>", 12, Font.BOLD, TEXT_PRIMARY);
        name.setBounds(10, 62, 190, 36);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(name);
 
        JLabel author = createLabel("✍ " + (b.authorofbook != null ? b.authorofbook.authorName : "Unknown"), 11, Font.PLAIN, TEXT_MUTED);
        author.setBounds(10, 100, 190, 18);
        author.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(author);
 
        JLabel isbn = createLabel("ISBN: " + b.isbn, 11, Font.PLAIN, TEXT_DIM);
        isbn.setBounds(10, 120, 190, 16);
        isbn.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(isbn);
 
        JLabel pages = createLabel("📄 " + b.numOfpag + " pages  ·  " + b.yearofpublish, 10, Font.PLAIN, TEXT_DIM);
        pages.setBounds(10, 138, 190, 16);
        pages.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(pages);
 
        // Availability badge
        JLabel badge;
        if (b.numOfCopyBook > 0) {
            badge = createLabel("✅ " + b.numOfCopyBook + " available", 11, Font.BOLD, ACCENT_GREEN);
        } else {
            badge = createLabel("⚠ Out of stock", 11, Font.BOLD, ACCENT_RED);
        }
        badge.setBounds(10, 158, 190, 18);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(badge);
 
        return card;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           📊 ANALYTICS DASHBOARD PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createAnalyticsDashboardPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("📊  Analytics Dashboard", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        // Collect data
        ArrayList<Book> books = new ArrayList<>();
        collectAllBooks(librarySystem.bookTree.rootOfbook, books);
        int totalBooks = books.size();
        int totalCopies = 0, borrowedCount = 0;
        for (Book b : books) totalCopies += b.numOfCopyBook;
        for (BorrowRecord r : librarySystem.activeRecords) if (!r.isReturned) borrowedCount++;
        int waitingCount = librarySystem.waitingQueue.borrowRecords.size();
 
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_DEEP);
 
        // ── STATS ROW ──────────────────────────────────────────────
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        statsRow.setBackground(BG_DEEP);
        statsRow.add(createStatCard("📚", "Total Titles",   String.valueOf(totalBooks),    ACCENT_BLUE));
        statsRow.add(createStatCard("📦", "Total Copies",   String.valueOf(totalCopies),   ACCENT_PURPLE));
        statsRow.add(createStatCard("📤", "Borrowed",       String.valueOf(borrowedCount),  ACCENT_GREEN));
        statsRow.add(createStatCard("⏳", "Waiting Queue",  String.valueOf(waitingCount),   ACCENT_RED));
 
        // Waiting queue alert
        if (waitingCount > 0) {
            JPanel alertPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(0xFF4757, false));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                    g2.setColor(ACCENT_RED);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                    g2.dispose();
                }
            };
            alertPanel.setOpaque(false);
            alertPanel.setBorder(new EmptyBorder(0, 12, 0, 12));
            JLabel alertIcon = createLabel("🔴", 18, Font.PLAIN, ACCENT_RED);
            JLabel alertText = createLabel(
                waitingCount + " student(s) in waiting queue! New copies returned — check queue to distribute.",
                13, Font.BOLD, ACCENT_RED);
            alertPanel.add(alertIcon);
            alertPanel.add(alertText);
            statsRow.add(alertPanel);
        }
 
        // ── CHARTS ROW ─────────────────────────────────────────────
        JPanel chartsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 16));
        chartsRow.setBackground(BG_DEEP);
 
        // Pie chart: available vs borrowed
        PieChartPanel pie = new PieChartPanel(totalCopies, borrowedCount);
        pie.setPreferredSize(new Dimension(300, 260));
        chartsRow.add(wrapInCard(pie, "📦  Stock Distribution"));
 
        // Bar chart: copies per book
        BarChartPanel bar = new BarChartPanel(books);
        bar.setPreferredSize(new Dimension(500, 260));
        chartsRow.add(wrapInCard(bar, "📊  Copies per Title"));
 
        // Most borrowed
        librarySystem.bookTree.calculateMostBorrowedBook();
        String topBook = librarySystem.bookTree.maxBorrowedNode != null
            ? librarySystem.bookTree.maxBorrowedNode.data.nameOfbook + " (" + librarySystem.bookTree.maxBorrowedNode.data.borrowcount + " borrows)"
            : "—";
 
        
        // --- ADDED: Most Read Author Analysis ---
        String topAuthor = "Unknown";
        int maxAuthCount = 0;
        HashMap<String, Integer> authMap = new HashMap<>();
        for (Book b : books) {
            if (b.authorofbook != null) {
                int count = authMap.getOrDefault(b.authorofbook.authorName, 0) + b.borrowcount;
                authMap.put(b.authorofbook.authorName, count);
                if (count > maxAuthCount) {
                    maxAuthCount = count;
                    topAuthor = b.authorofbook.authorName;
                }
            }
        }
        if (maxAuthCount == 0) topAuthor = "No data yet";
        JPanel infoCard = createInfoBlock("🏆 Most Borrowed", topBook, "✍ Top Author", topAuthor);

        infoCard.setPreferredSize(new Dimension(260, 260));
        chartsRow.add(wrapInCard(infoCard, "📋  Quick Facts"));
 
        content.add(statsRow, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(chartsRow);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        content.add(scroll, BorderLayout.CENTER);
 
        outer.add(content, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //            🌳 AVL TREE VISUALIZER PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createTreeVisualizerPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("🌳  AVL Tree Visualizer", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(16, 20, 8, 0));
        outer.add(title, BorderLayout.NORTH);
 
        // Toggle buttons
        JPanel toggleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        toggleRow.setBackground(BG_DEEP);
        GlowButton btnAVL  = new GlowButton("📚  AVL Book Tree", ACCENT_BLUE);
        GlowButton btnHeap = new GlowButton("⏳  Waiting Queue Heap", ACCENT_RED);
        btnAVL.setGlowing(true);
        toggleRow.add(btnAVL);
        toggleRow.add(btnHeap);
        outer.add(toggleRow, BorderLayout.SOUTH);
 
        // Canvas wrapper
        JPanel canvasWrapper = new JPanel(new BorderLayout());
        canvasWrapper.setBackground(BG_DEEP);
 
        AVLTreeCanvas avlCanvas = new AVLTreeCanvas(librarySystem.bookTree.rootOfbook, false);
        HeapTreeCanvas heapCanvas = new HeapTreeCanvas(librarySystem.waitingQueue.borrowRecords);
 
        JScrollPane scrollAVL  = wrapScrollDark(avlCanvas);
        JScrollPane scrollHeap = wrapScrollDark(heapCanvas);
 
        canvasWrapper.add(scrollAVL, BorderLayout.CENTER);
 
        btnAVL.addActionListener(e -> {
            canvasWrapper.removeAll();
            canvasWrapper.add(scrollAVL, BorderLayout.CENTER);
            canvasWrapper.revalidate();
            canvasWrapper.repaint();
            btnAVL.setGlowing(true);
            btnHeap.setGlowing(false);
        });
        btnHeap.addActionListener(e -> {
            canvasWrapper.removeAll();
            canvasWrapper.add(scrollHeap, BorderLayout.CENTER);
            canvasWrapper.revalidate();
            canvasWrapper.repaint();
            btnHeap.setGlowing(true);
            btnAVL.setGlowing(false);
        });
 
        outer.add(canvasWrapper, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              MY BORROWED BOOKS PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createMyBooksPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("📤  My Borrowed Books", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        String[] cols = {"Book Title", "ISBN", "Borrow Date", "Return Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
 
        for (BorrowRecord r : librarySystem.activeRecords) {
            if (r.member.id == loggedMember.id) {
                model.addRow(new Object[]{
                    r.book.nameOfbook, r.book.isbn,
                    r.borrowDate.toString(), r.returnDate.toString(),
                    r.isReturned ? "✅ Returned" : "📤 Borrowed"
                });
            }
        }
 
        JTable table = new JTable(model);
        styleDarkTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(new EmptyBorder(12, 16, 16, 16));
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              NOTIFICATIONS PANEL (Student Inbox)
    // ═══════════════════════════════════════════════════════════════
    static JPanel createNotificationsPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        // Header row
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(BG_DEEP);
        headerRow.setBorder(new EmptyBorder(20, 20, 8, 20));
        JLabel title = createLabel(ICO_BELL + "  Notifications Inbox", 20, Font.BOLD, TEXT_PRIMARY);
        headerRow.add(title, BorderLayout.WEST);
 
        ArrayList<String> msgs = notificationsStore.getOrDefault(
            loggedMember.id, new ArrayList<>());
 
        JLabel countBadge = new JLabel(msgs.size() > 0 ? msgs.size() + " new" : "0 messages");
        countBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        countBadge.setForeground(msgs.size() > 0 ? ACCENT_RED : TEXT_MUTED);
        countBadge.setBorder(new EmptyBorder(4, 12, 4, 12));
        headerRow.add(countBadge, BorderLayout.EAST);
        outer.add(headerRow, BorderLayout.NORTH);
 
        // Messages list
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG_DEEP);
        listPanel.setBorder(new EmptyBorder(8, 16, 16, 16));
 
        if (msgs.isEmpty()) {
            JPanel emptyCard = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BG_CARD);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            emptyCard.setOpaque(false);
            emptyCard.setBorder(new EmptyBorder(30, 30, 30, 30));
            emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
            JLabel emptyLbl = createLabel(ICO_BELL + "  No notifications yet. You will be notified when a requested book becomes available.", 13, Font.PLAIN, TEXT_MUTED);
            emptyLbl.setHorizontalAlignment(SwingConstants.CENTER);
            emptyCard.add(emptyLbl, BorderLayout.CENTER);
            listPanel.add(emptyCard);
        } else {
            for (int i = 0; i < msgs.size(); i++) {
                final String msg = msgs.get(i);
                JPanel card = new JPanel(null) {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(BG_CARD);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                        // Red left accent
                        g2.setColor(ACCENT_RED);
                        g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                        g2.setColor(new Color(0xFF4757, false));
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.07f));
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                        g2.setColor(BORDER_COLOR);
                        g2.setStroke(new BasicStroke(1f));
                        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                card.setOpaque(false);
                card.setPreferredSize(new Dimension(Integer.MAX_VALUE, 68));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
                JLabel ico = createLabel(ICO_BELL, 16, Font.BOLD, ACCENT_RED);
                ico.setBounds(14, 22, 24, 24);
                card.add(ico);
                JLabel msgLbl = new JLabel("<html>" + msg + "</html>");
                msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                msgLbl.setForeground(TEXT_PRIMARY);
                msgLbl.setBounds(46, 8, 780, 52);
                card.add(msgLbl);
                listPanel.add(card);
                listPanel.add(Box.createVerticalStrut(8));
            }
        }
 
        JScrollPane scroll = wrapScrollDark(listPanel);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }
    static JPanel createBorrowReturnPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel(ICO_BORROW + "  Borrow / Return Book", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        JPanel form = new JPanel(null);
        form.setBackground(BG_DEEP);
        form.setPreferredSize(new Dimension(640, 540));
 
        // ── ISBN field ──
        JLabel isbnL = createLabel("Book ISBN:", 13, Font.PLAIN, TEXT_MUTED);
        isbnL.setBounds(40, 30, 200, 20);
        form.add(isbnL);
        RoundedTextField isbnF = new RoundedTextField("e.g. 101");
        isbnF.setBounds(40, 54, 340, 42);
        form.add(isbnF);
 
        GlowButton borrowBtn = new GlowButton(ICO_BORROW + "  Borrow Book", ACCENT_GREEN);
        borrowBtn.setBounds(40, 114, 180, 44);
        form.add(borrowBtn);
        GlowButton returnBtn = new GlowButton(ICO_RETURN + "  Return Book", ACCENT_BLUE);
        returnBtn.setBounds(234, 114, 180, 44);
        form.add(returnBtn);
 
        JLabel feedbackL = new JLabel("");
        feedbackL.setFont(new Font("Segoe UI", Font.BOLD, 13));
        feedbackL.setForeground(ACCENT_GREEN);
        feedbackL.setBounds(40, 170, 560, 22);
        form.add(feedbackL);
 
        // ── Book info preview card ──
        JPanel previewCard = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                if (!isVisible()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(ACCENT_BLUE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        previewCard.setOpaque(false);
        previewCard.setBounds(40, 204, 480, 110);
        previewCard.setVisible(false);
        JLabel previewTitle  = createLabel("", 14, Font.BOLD, TEXT_PRIMARY);
        previewTitle.setBounds(16, 10, 448, 22);
        JLabel previewAuthor = createLabel("", 12, Font.PLAIN, TEXT_MUTED);
        previewAuthor.setBounds(16, 34, 448, 18);
        JLabel previewISBN   = createLabel("", 12, Font.PLAIN, TEXT_DIM);
        previewISBN.setBounds(16, 54, 448, 18);
        JLabel previewCopies = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        previewCopies.setBounds(16, 74, 448, 22);
        previewCard.add(previewTitle); previewCard.add(previewAuthor);
        previewCard.add(previewISBN);  previewCard.add(previewCopies);
        form.add(previewCard);
 
        // Live preview on typing
        isbnF.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                String txt = isbnF.getText().trim();
                if (txt.isEmpty()) { previewCard.setVisible(false); return; }
                try {
                    int isbn = Integer.parseInt(txt);
                    Book bk = librarySystem.bookTree.search(isbn);
                    if (bk != null) {
                        previewTitle.setText(ICO_BOOK + "  " + bk.nameOfbook);
                        previewAuthor.setText("Author: " + (bk.authorofbook != null ? bk.authorofbook.authorName : "Unknown"));
                        previewISBN.setText("ISBN: " + bk.isbn + "   Pages: " + bk.numOfpag + "   Year: " + bk.yearofpublish);
                        if (bk.numOfCopyBook > 0) {
                            previewCopies.setForeground(ACCENT_GREEN);
                            previewCopies.setText("Available: " + bk.numOfCopyBook + " copies");
                        } else {
                            previewCopies.setForeground(ACCENT_RED);
                            previewCopies.setText("Out of stock — you will be added to waiting queue");
                        }
                        previewCard.setVisible(true);
                    } else { previewCard.setVisible(false); }
                } catch (NumberFormatException ex) { previewCard.setVisible(false); }
                form.revalidate(); form.repaint();
            }
        });
 
        // BORROW
        borrowBtn.addActionListener(e -> {
            String txt = isbnF.getText().trim();
            if (txt.isEmpty()) { feedbackL.setForeground(ACCENT_RED); feedbackL.setText("Please enter a Book ISBN."); return; }
            try {
                int isbn = Integer.parseInt(txt);
                Book bk = librarySystem.bookTree.search(isbn);
                if (bk == null) {
                    feedbackL.setForeground(ACCENT_RED);
                    feedbackL.setText(ICO_BOOK + "  Book ISBN " + isbn + " does not exist.");
                } else if (bk.numOfCopyBook > 0) {
                    int currentBorrows = librarySystem.countCurrentBorrowsForMember(loggedMember.id);
                    if (currentBorrows >= 3) {
                        feedbackL.setForeground(ACCENT_RED);
                        feedbackL.setText("Limit reached: you already hold 3 borrowed books.");
                    } else {
                        bk.borrowcount++;
                        bk.numOfCopyBook--;
                        BorrowRecord rec = new BorrowRecord(bk, loggedMember);
                        librarySystem.activeRecords.add(rec);
                        feedbackL.setForeground(ACCENT_GREEN);
                        feedbackL.setText(ICO_BORROW + "  \"" + bk.nameOfbook + "\" borrowed! Due: " + rec.returnDate);
                    }
                } else {
                    feedbackL.setForeground(ACCENT_GOLD);
                    feedbackL.setText(ICO_BELL + "  Book out of stock — added to waiting queue. You will be notified when available.");
                    BorrowRecord rec = new BorrowRecord(bk, loggedMember);
                    rec.wantsNotification = true;
                    librarySystem.waitingQueue.enqueue(rec);
                }
                isbnF.setText("e.g. 101"); previewCard.setVisible(false);
            } catch (NumberFormatException ex) {
                feedbackL.setForeground(ACCENT_RED); feedbackL.setText("Invalid ISBN.");
                isbnF.setText("e.g. 101");
            }
        });
 
        // RETURN
        returnBtn.addActionListener(e -> {
            String txt = isbnF.getText().trim();
            if (txt.isEmpty()) { feedbackL.setForeground(ACCENT_RED); feedbackL.setText("Please enter a Book ISBN."); return; }
            try {
                int isbn = Integer.parseInt(txt);
                boolean hasRecord = false;
                for (BorrowRecord r : librarySystem.activeRecords)
                    if (r.member.id == loggedMember.id && r.book.isbn == isbn && !r.isReturned) { hasRecord = true; break; }
                if (!hasRecord) {
                    feedbackL.setForeground(ACCENT_RED);
                    feedbackL.setText("No active borrow found for ISBN " + isbn + " under your account.");
                } else {
                    BorrowRecord nextWaiting = null;
                    for (BorrowRecord r : librarySystem.waitingQueue.borrowRecords)
                        if (r.book.isbn == isbn) { nextWaiting = r; break; }
                    librarySystem.returnBook(loggedMember.id, isbn);
                    if (nextWaiting != null && nextWaiting.wantsNotification) {
                        pushNotification(nextWaiting.member.id,
                            "Your requested book <b>\"" + nextWaiting.book.nameOfbook + "\"</b> (ISBN: " + isbn + ") is now available! Please visit the library to pick it up.");
                    }
                    Book bk = librarySystem.bookTree.search(isbn);
                    String bookName = bk != null ? bk.nameOfbook : "ISBN " + isbn;
                    feedbackL.setForeground(ACCENT_GREEN);
                    feedbackL.setText(ICO_RETURN + "  \"" + bookName + "\" returned successfully!");
                }
                isbnF.setText("e.g. 101"); previewCard.setVisible(false);
            } catch (NumberFormatException ex) {
                feedbackL.setForeground(ACCENT_RED); feedbackL.setText("Invalid ISBN.");
                isbnF.setText("e.g. 101");
            }
        });
 
        outer.add(form, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              EDIT PROFILE PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createEditProfilePanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("👤  Edit Profile", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        JPanel form = new JPanel(null);
        form.setBackground(BG_DEEP);
        form.setPreferredSize(new Dimension(600, 560));
 
        int y = 24, gap = 68;
        String[][] fields = {
            {"Full Name:",    loggedMember.name},
            {"Age:",          String.valueOf(loggedMember.age)},
            {"Nationality:",  loggedMember.nationality},
            {"Status:",       loggedMember.status}
        };
        RoundedTextField[] tfs = new RoundedTextField[fields.length];
        for (int i = 0; i < fields.length; i++) {
            JLabel lbl = createLabel(fields[i][0], 12, Font.PLAIN, TEXT_MUTED);
            lbl.setBounds(40, y, 200, 18);
            form.add(lbl);
            tfs[i] = new RoundedTextField(fields[i][1]);
            tfs[i].setBounds(40, y+22, 340, 38);
            // Override getText so seeded value isn't treated as placeholder
            final String seed = fields[i][1];
            form.add(tfs[i]);
            y += gap;
        }
 
        GlowButton saveBtn = new GlowButton("💾  Save Changes", ACCENT_BLUE);
        saveBtn.setBounds(40, y + 8, 200, 42);
        form.add(saveBtn);
 
        JLabel feedbackL = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        feedbackL.setBounds(40, y + 58, 420, 22);
        form.add(feedbackL);
 
        saveBtn.addActionListener(e -> {
            String newName = tfs[0].getText().trim();
            if (!newName.isEmpty()) loggedMember.name = newName;
            try { loggedMember.age = Integer.parseInt(tfs[1].getText().trim()); } catch (Exception ex) {}
            String nat = tfs[2].getText().trim();
            if (!nat.isEmpty()) loggedMember.nationality = nat;
            String st  = tfs[3].getText().trim();
            if (!st.isEmpty())  loggedMember.status = st;
            memberRegistry.put(loggedMember.id, loggedMember);
            feedbackL.setForeground(ACCENT_GREEN);
            feedbackL.setText("✅ Profile updated successfully!");
        });
 
        // ── Change Password section ─────────────────────────
        y += 72;
        JSeparator sepLine = new JSeparator();
        sepLine.setBounds(40, y, 380, 2);
        sepLine.setForeground(BORDER_COLOR);
        form.add(sepLine);
        y += 14;
 
        JLabel chPwTitle = createLabel("🔑  Change Password", 14, Font.BOLD, ACCENT_PURPLE);
        chPwTitle.setBounds(40, y, 300, 22);
        form.add(chPwTitle);
        y += 30;
 
        JLabel curPwL = createLabel("Current Password:", 12, Font.PLAIN, TEXT_MUTED);
        curPwL.setBounds(40, y, 200, 18);
        form.add(curPwL);
        RoundedPasswordField curPwF = new RoundedPasswordField("Current password...");
        curPwF.setBounds(40, y+20, 320, 38);
        form.add(createEyeButton(curPwF)).setBounds(365, y+23, 32, 32);
        form.add(curPwF);
        y += 66;
 
        JLabel newPwL = createLabel("New Password:", 12, Font.PLAIN, TEXT_MUTED);
        newPwL.setBounds(40, y, 200, 18);
        form.add(newPwL);
        RoundedPasswordField newPwF = new RoundedPasswordField("New password...");
        newPwF.setBounds(40, y+20, 320, 38);
        form.add(createEyeButton(newPwF)).setBounds(365, y+23, 32, 32);
        form.add(newPwF);
        y += 66;
 
        GlowButton chPwBtn = new GlowButton("🔄  Update Password", ACCENT_PURPLE);
        chPwBtn.setBounds(40, y, 210, 42);
        form.add(chPwBtn);
 
        JLabel pwFeedback = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        pwFeedback.setBounds(40, y + 50, 420, 22);
        form.add(pwFeedback);
 
        chPwBtn.addActionListener(e -> {
            if (loggedRole.equals("admin")) {
                pwFeedback.setForeground(ACCENT_RED);
                pwFeedback.setText("⚠ Admin password cannot be changed here.");
                return;
            }
            String cur = new String(curPwF.getPassword()).trim();
            String nw  = new String(newPwF.getPassword()).trim();
            String stored = passwordStore.get(loggedMember.id);
            if (stored != null && !stored.equals(cur)) {
                pwFeedback.setForeground(ACCENT_RED);
                pwFeedback.setText("❌ Current password is incorrect.");
                return;
            }
            if (nw.isEmpty()) {
                pwFeedback.setForeground(ACCENT_RED);
                pwFeedback.setText("⚠ New password cannot be empty.");
                return;
            }
            passwordStore.put(loggedMember.id, nw);
            pwFeedback.setForeground(ACCENT_GREEN);
            pwFeedback.setText("✅ Password updated successfully!");
        });
 
        y += 78;
 
        
        // ── Professional Danger Zone: Account Deletion ──
        y += 78;
        JSeparator sepLine2 = new JSeparator();
        sepLine2.setBounds(40, y, 420, 2);
        sepLine2.setForeground(ACCENT_RED);
        form.add(sepLine2);
        y += 14;

        JLabel delTitle = createLabel("\\u26A0  Danger Zone", 14, Font.BOLD, ACCENT_RED);
        delTitle.setBounds(40, y, 300, 22);
        form.add(delTitle);
        y += 28;

        JLabel delInfo = createLabel("<html><b>Permanently delete your account.</b><br>All your data will be erased and active borrows returned.</html>", 11, Font.PLAIN, TEXT_MUTED);
        delInfo.setBounds(40, y, 420, 34);
        form.add(delInfo);
        y += 42;

        GlowButton delBtn = new GlowButton("\\uD83D\\uDDD1  Delete My Account", ACCENT_RED);
        delBtn.setBounds(40, y, 220, 45);
        form.add(delBtn);

        delBtn.addActionListener(e -> {
            if (loggedRole.equals("admin")) {
                JOptionPane.showMessageDialog(mainFrame, "Admin account cannot be deleted.", "System Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(mainFrame, 
                "ARE YOU ABSOLUTELY SURE?\\nThis action is irreversible and all data will be lost.", 
                "Final Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                // Return books
                for (BorrowRecord r : librarySystem.activeRecords) {
                    if (r.member.id == loggedMember.id && !r.isReturned) {
                        r.isReturned = true;
                        Book bk = librarySystem.bookTree.search(r.book.isbn);
                        if (bk != null) bk.numOfCopyBook++;
                    }
                }
                memberRegistry.remove(loggedMember.id);
                passwordStore.remove(loggedMember.id);
                avatarStore.remove(String.valueOf(loggedMember.id));
                loggedMember = null;
                loggedRole = "";
                animateFadeOut(mainFrame, () -> showLoginScreen());
            }
        });

 
        JScrollPane scroll = wrapScrollDark(form);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              EXTEND / RETURN PANEL (Student)
    // ═══════════════════════════════════════════════════════════════
    static JPanel createExtendDatePanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel(ICO_RETURN + "  Manage My Borrowed Books", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        JPanel form = new JPanel(null);
        form.setBackground(BG_DEEP);
        form.setPreferredSize(new Dimension(640, 420));
 
        // My active books as quick-select chips
        JLabel myBooksL = createLabel("Your active borrows:", 12, Font.BOLD, TEXT_MUTED);
        myBooksL.setBounds(40, 20, 400, 18);
        form.add(myBooksL);
 
        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        chipsPanel.setBackground(BG_DEEP);
        chipsPanel.setOpaque(false);
        chipsPanel.setBounds(40, 42, 580, 42);
        form.add(chipsPanel);
 
        RoundedTextField isbnF = new RoundedTextField("e.g. 101");
        isbnF.setBounds(40, 100, 280, 40);
 
        // Build chips for current borrows
        for (BorrowRecord r : librarySystem.activeRecords) {
            if (r.member.id == loggedMember.id && !r.isReturned) {
                JButton chip = new JButton("ISBN " + r.book.isbn);
                chip.setFont(new Font("Segoe UI", Font.BOLD, 11));
                chip.setForeground(TEXT_PRIMARY);
                chip.setBackground(BG_PANEL);
                chip.setBorder(new RoundedBorder(8, ACCENT_BLUE));
                chip.setFocusPainted(false);
                chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                final int isbn = r.book.isbn;
                chip.addActionListener(ev -> isbnF.setText(String.valueOf(isbn)));
                chipsPanel.add(chip);
            }
        }
 
        JLabel isbnL = createLabel("Book ISBN:", 12, Font.PLAIN, TEXT_MUTED);
        isbnL.setBounds(40, 94, 200, 18);
        form.add(isbnL);
        form.add(isbnF);
 
        // ── RETURN button ──
        GlowButton returnBtn = new GlowButton(ICO_RETURN + "  Return Book", ACCENT_BLUE);
        returnBtn.setBounds(40, 155, 190, 44);
        form.add(returnBtn);
 
        // ── EXTEND section ──
        JLabel daysL = createLabel("Extra Days to Extend:", 12, Font.PLAIN, TEXT_MUTED);
        daysL.setBounds(40, 214, 200, 18);
        form.add(daysL);
        RoundedTextField daysF = new RoundedTextField("e.g. 7");
        daysF.setBounds(40, 236, 180, 40);
        form.add(daysF);
 
        GlowButton extBtn = new GlowButton(ICO_BORROW + "  Extend Deadline", ACCENT_PURPLE);
        extBtn.setBounds(40, 292, 210, 44);
        form.add(extBtn);
 
        JLabel fb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        fb.setBounds(40, 352, 560, 22);
        form.add(fb);
 
        // Return action
        returnBtn.addActionListener(e -> {
            String txt = isbnF.getText().trim();
            if (txt.isEmpty()) { fb.setForeground(ACCENT_RED); fb.setText("Please enter a Book ISBN."); return; }
            try {
                int isbn = Integer.parseInt(txt);
                boolean hasRecord = false;
                for (BorrowRecord r : librarySystem.activeRecords)
                    if (r.member.id == loggedMember.id && r.book.isbn == isbn && !r.isReturned) { hasRecord = true; break; }
                if (!hasRecord) {
                    fb.setForeground(ACCENT_RED); fb.setText("No active borrow found for ISBN " + isbn + ".");
                } else {
                    BorrowRecord nextWaiting = null;
                    for (BorrowRecord r : librarySystem.waitingQueue.borrowRecords)
                        if (r.book.isbn == isbn) { nextWaiting = r; break; }
                    librarySystem.returnBook(loggedMember.id, isbn);
                    if (nextWaiting != null && nextWaiting.wantsNotification) {
                        pushNotification(nextWaiting.member.id,
                            "Your requested book <b>\"" + nextWaiting.book.nameOfbook + "\"</b> (ISBN: " + isbn + ") is now available! Please visit the library to pick it up.");
                    }
                    Book bk = librarySystem.bookTree.search(isbn);
                    fb.setForeground(ACCENT_GREEN);
                    fb.setText(ICO_RETURN + "  \"" + (bk != null ? bk.nameOfbook : "Book") + "\" returned successfully!");
                }
                isbnF.setText("e.g. 101");
            } catch (NumberFormatException ex) { fb.setForeground(ACCENT_RED); fb.setText("Invalid ISBN."); isbnF.setText("e.g. 101"); }
        });
 
        // Extend action
        extBtn.addActionListener(e -> {
            String txt = isbnF.getText().trim();
            if (txt.isEmpty()) { fb.setForeground(ACCENT_RED); fb.setText("Please enter a Book ISBN."); return; }
            try {
                int isbn = Integer.parseInt(txt);
                int days = Integer.parseInt(daysF.getText().trim());
                LocalDate newDate = LocalDate.now().plusDays(14 + days);
                boolean ok = librarySystem.update(loggedMember.id, isbn, newDate);
                fb.setForeground(ok ? ACCENT_GREEN : ACCENT_RED);
                fb.setText(ok ? ICO_BORROW + "  Deadline extended to " + newDate : "No active borrow found for ISBN " + isbn + ".");
                isbnF.setText("e.g. 101"); daysF.setText("e.g. 7");
            } catch (NumberFormatException ex) { fb.setForeground(ACCENT_RED); fb.setText("Invalid input."); isbnF.setText("e.g. 101"); }
        });
 
        outer.add(form, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              ADMIN: MANAGE BOOKS PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createAdminManageBooksPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("⚙️  Manage Books", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_CARD);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
 
        // ─ Add Book tab ─
        JPanel addTab = new JPanel(null);
        addTab.setBackground(BG_DEEP);
        String[] addFields = {"ISBN:", "Title:", "Author:", "Pages:", "Copies:", "Publish Year:"};
        RoundedTextField[] addTFs = new RoundedTextField[addFields.length];
        int y = 20;
        for (int i = 0; i < addFields.length; i++) {
            JLabel l = createLabel(addFields[i], 12, Font.PLAIN, TEXT_MUTED);
            l.setBounds(30, y, 160, 18); addTab.add(l);
            addTFs[i] = new RoundedTextField(""); addTFs[i].setBounds(30, y+22, 320, 38); addTab.add(addTFs[i]);
            y += 68;
        }
        GlowButton addBtn = new GlowButton("➕  Add Book", ACCENT_GREEN);
        addBtn.setBounds(30, y+10, 160, 42); addTab.add(addBtn);
        JLabel addFb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        addFb.setBounds(30, y+62, 380, 22); addTab.add(addFb);
        addBtn.addActionListener(e -> {
            try {
                int isbn = Integer.parseInt(addTFs[0].getText().trim());
                String bTitle = addTFs[1].getText().trim();
                String auth   = addTFs[2].getText().trim();
                int pages  = Integer.parseInt(addTFs[3].getText().trim());
                int copies = Integer.parseInt(addTFs[4].getText().trim());
                String year   = addTFs[5].getText().trim();
                librarySystem.bookTree.insertBook(new Book(isbn, bTitle, new Author(auth, 0), pages, copies, year));
                addFb.setForeground(ACCENT_GREEN);
                addFb.setText("✅ Book added to AVL Tree!");
            } catch (Exception ex) { addFb.setText("⚠ Invalid data"); addFb.setForeground(ACCENT_RED); }
        });
        tabs.addTab("➕ Add Book", wrapScrollDark2(addTab));
 
        // ─ Delete Book tab ─
        JPanel delTab = new JPanel(null);
        delTab.setBackground(BG_DEEP);
        JLabel dl = createLabel("ISBN to Delete:", 12, Font.PLAIN, TEXT_MUTED);
        dl.setBounds(30, 30, 200, 18); delTab.add(dl);
        RoundedTextField delF = new RoundedTextField("e.g. 101");
        delF.setBounds(30, 52, 280, 38); delTab.add(delF);
        GlowButton delBtn = new GlowButton("🗑  Delete Book", ACCENT_RED);
        delBtn.setBounds(30, 106, 180, 42); delTab.add(delBtn);
        JLabel delFb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        delFb.setBounds(30, 160, 400, 22); delTab.add(delFb);
        delBtn.addActionListener(e -> {
            try {
                int isbn = Integer.parseInt(delF.getText().trim());
                Book bk = librarySystem.bookTree.search(isbn);
                if (bk != null) {
                    librarySystem.bookTree.rootOfbook = librarySystem.bookTree.delete(librarySystem.bookTree.rootOfbook, bk);
                    delFb.setForeground(ACCENT_GREEN); delFb.setText("✅ Book deleted from AVL Tree.");
                } else { delFb.setForeground(ACCENT_RED); delFb.setText("❌ Book not found."); }
            } catch (Exception ex) { delFb.setText("⚠ Invalid ISBN"); delFb.setForeground(ACCENT_RED); }
        });
        tabs.addTab("🗑 Delete Book", delTab);
 
        // ─ Modify Copies tab ─
        JPanel modTab = new JPanel(null);
        modTab.setBackground(BG_DEEP);
        JLabel ml = createLabel("ISBN:", 12, Font.PLAIN, TEXT_MUTED);
        ml.setBounds(30, 30, 200, 18); modTab.add(ml);
        RoundedTextField modIsbn = new RoundedTextField("e.g. 101");
        modIsbn.setBounds(30, 52, 260, 38); modTab.add(modIsbn);
        JLabel al = createLabel("Amount:", 12, Font.PLAIN, TEXT_MUTED);
        al.setBounds(30, 104, 200, 18); modTab.add(al);
        RoundedTextField modAmt = new RoundedTextField("e.g. 3");
        modAmt.setBounds(30, 126, 260, 38); modTab.add(modAmt);
        GlowButton addCopies = new GlowButton("➕ Add Copies", ACCENT_GREEN);
        addCopies.setBounds(30, 182, 160, 42); modTab.add(addCopies);
        GlowButton remCopies = new GlowButton("➖ Remove Copies", ACCENT_RED);
        remCopies.setBounds(205, 182, 180, 42); modTab.add(remCopies);
        JLabel modFb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        modFb.setBounds(30, 240, 440, 22); modTab.add(modFb);
        ActionListener modAction = e -> {
            try {
                int isbn = Integer.parseInt(modIsbn.getText().trim());
                int amt  = Integer.parseInt(modAmt.getText().trim());
                int mode = (e.getSource() == addCopies) ? 1 : 2;
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                java.io.PrintStream old = System.out;
                System.setOut(new java.io.PrintStream(baos));
                librarySystem.modifyBookCopies(isbn, amt, mode);
                System.setOut(old);
                String msg = baos.toString().trim();
                modFb.setForeground(msg.contains("✅") ? ACCENT_GREEN : ACCENT_RED);
                modFb.setText(msg.length() > 80 ? msg.substring(0, 80) + "..." : msg);
            } catch (Exception ex) { modFb.setText("⚠ Invalid input"); modFb.setForeground(ACCENT_RED); }
        };
        addCopies.addActionListener(modAction);
        remCopies.addActionListener(modAction);
        tabs.addTab("⚙ Modify Copies", modTab);
 
        // ─ Manage Waiting Queue tab ─
        JPanel qTab = new JPanel(null);
        qTab.setBackground(BG_DEEP);
 
        JLabel qTitle = createLabel("Waiting Queue — Add / Remove Student", 13, Font.BOLD, ACCENT_GOLD);
        qTitle.setBounds(20, 14, 440, 22); qTab.add(qTitle);
 
        // ADD to queue
        JLabel addQTitle = createLabel("➕  Add Student to Queue:", 12, Font.BOLD, ACCENT_GREEN);
        addQTitle.setBounds(20, 46, 300, 20); qTab.add(addQTitle);
 
        String[] qAddLabels = {"Student ID:", "Student Name:", "Academic Year (1-4):", "Book ISBN:", "Status:", "Age:", "Nationality:"};
        RoundedTextField[] qAddFields = new RoundedTextField[qAddLabels.length];
        int qy = 72;
        for (int i = 0; i < qAddLabels.length; i++) {
            JLabel l = createLabel(qAddLabels[i], 11, Font.PLAIN, TEXT_MUTED);
            l.setBounds(20, qy, 180, 16); qTab.add(l);
            qAddFields[i] = new RoundedTextField("");
            qAddFields[i].setBounds(20, qy+18, 280, 34); qTab.add(qAddFields[i]);
            qy += 58;
        }
        JCheckBox notifChk = new JCheckBox("Send SMS Notification when book available");
        notifChk.setForeground(TEXT_MUTED); notifChk.setBackground(BG_DEEP);
        notifChk.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        notifChk.setBounds(20, qy, 360, 24); qTab.add(notifChk);
        qy += 30;
 
        GlowButton addQBtn = new GlowButton("➕  Add to Queue", ACCENT_GREEN);
        addQBtn.setBounds(20, qy, 180, 40); qTab.add(addQBtn);
        JLabel qFb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        qFb.setBounds(20, qy + 48, 400, 22); qTab.add(qFb);
 
        addQBtn.addActionListener(e -> {
            try {
                int sid    = Integer.parseInt(qAddFields[0].getText().trim());
                String sname = qAddFields[1].getText().trim();
                int yr     = Integer.parseInt(qAddFields[2].getText().trim());
                int bisbn  = Integer.parseInt(qAddFields[3].getText().trim());
                String sst = qAddFields[4].getText().trim();
                int age    = Integer.parseInt(qAddFields[5].getText().trim());
                String nat = qAddFields[6].getText().trim();
                if (sname.isEmpty()) sname = "Student " + sid;
                if (sst.isEmpty())   sst   = "active";
                if (nat.isEmpty())   nat   = "Unknown";
                Member nm = memberRegistry.containsKey(sid) ? memberRegistry.get(sid)
                          : new Member(sid, sname, yr, sst, age, nat);
                nm.name = sname; nm.year = yr; nm.status = sst; nm.age = age; nm.nationality = nat;
                memberRegistry.put(sid, nm);
                Book bk = librarySystem.bookTree.search(bisbn);
                if (bk == null) { qFb.setForeground(ACCENT_RED); qFb.setText("Book ISBN not found."); return; }
                // Check if book actually has copies available — warn admin
                if (bk.numOfCopyBook > 0) {
                    qFb.setForeground(ACCENT_GOLD);
                    qFb.setText(ICO_BOOK + "  Note: Book has " + bk.numOfCopyBook + " copies available — student can borrow directly. Adding to queue anyway.");
                }
                BorrowRecord rec = new BorrowRecord(bk, nm);
                rec.wantsNotification = notifChk.isSelected();
                librarySystem.waitingQueue.enqueue(rec);
                qFb.setForeground(ACCENT_GREEN);
                qFb.setText("Student " + sid + " (" + sname + ") added to waiting queue.");
                // Clear all fields
                for (RoundedTextField tf : qAddFields) tf.setText("");
                notifChk.setSelected(false);
            } catch (Exception ex) { qFb.setForeground(ACCENT_RED); qFb.setText("Invalid input: " + ex.getMessage()); }
        });
 
        // REMOVE from queue
        qy += 76;
        JSeparator qSep = new JSeparator(); qSep.setBounds(20, qy, 400, 2); qSep.setForeground(BORDER_COLOR); qTab.add(qSep);
        qy += 10;
 
        JLabel remQTitle = createLabel("🗑  Remove Student from Queue:", 12, Font.BOLD, ACCENT_RED);
        remQTitle.setBounds(20, qy, 300, 20); qTab.add(remQTitle);
        qy += 28;
 
        JLabel remIdL = createLabel("Student ID to Remove:", 11, Font.PLAIN, TEXT_MUTED);
        remIdL.setBounds(20, qy, 200, 16); qTab.add(remIdL);
        RoundedTextField remIdF = new RoundedTextField("e.g. 1002");
        remIdF.setBounds(20, qy+18, 240, 34); qTab.add(remIdF);
        qy += 60;
 
        GlowButton remQBtn = new GlowButton("🗑  Remove from Queue", ACCENT_RED);
        remQBtn.setBounds(20, qy, 220, 40); qTab.add(remQBtn);
        JLabel remFb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        remFb.setBounds(20, qy + 48, 400, 22); qTab.add(remFb);
 
        remQBtn.addActionListener(e -> {
            try {
                int sid = Integer.parseInt(remIdF.getText().trim());
                boolean removed = false;
                for (int i = 0; i < librarySystem.waitingQueue.borrowRecords.size(); i++) {
                    if (librarySystem.waitingQueue.borrowRecords.get(i).member.id == sid) {
                        librarySystem.waitingQueue.borrowRecords.remove(i);
                        if (!librarySystem.waitingQueue.borrowRecords.isEmpty())
                            librarySystem.waitingQueue.max_haep(librarySystem.waitingQueue.borrowRecords, 0);
                        removed = true; break;
                    }
                }
                remFb.setForeground(removed ? ACCENT_GREEN : ACCENT_RED);
                remFb.setText(removed ? "✅ Student " + sid + " removed from queue." : "❌ Student not found in queue.");
            } catch (Exception ex) { remFb.setForeground(ACCENT_RED); remFb.setText("⚠ Invalid ID"); }
        });
 
        // UPDATE year in queue
        qy += 72;
        JSeparator qSep2 = new JSeparator(); qSep2.setBounds(20, qy, 400, 2); qSep2.setForeground(BORDER_COLOR); qTab.add(qSep2);
        qy += 10;
 
        JLabel updQTitle = createLabel("✏️  Update Student Year in Queue:", 12, Font.BOLD, ACCENT_PURPLE);
        updQTitle.setBounds(20, qy, 320, 20); qTab.add(updQTitle);
        qy += 28;
        JLabel updIdL = createLabel("Student ID:", 11, Font.PLAIN, TEXT_MUTED);
        updIdL.setBounds(20, qy, 160, 16); qTab.add(updIdL);
        RoundedTextField updIdF = new RoundedTextField("e.g. 1002");
        updIdF.setBounds(20, qy+18, 200, 34); qTab.add(updIdF);
        JLabel updYrL = createLabel("New Year:", 11, Font.PLAIN, TEXT_MUTED);
        updYrL.setBounds(240, qy, 120, 16); qTab.add(updYrL);
        RoundedTextField updYrF = new RoundedTextField("1-4");
        updYrF.setBounds(240, qy+18, 120, 34); qTab.add(updYrF);
        qy += 60;
        GlowButton updQBtn = new GlowButton("✏️  Update Priority", ACCENT_PURPLE);
        updQBtn.setBounds(20, qy, 200, 40); qTab.add(updQBtn);
        JLabel updFb = createLabel("", 12, Font.BOLD, ACCENT_GREEN);
        updFb.setBounds(20, qy + 48, 400, 22); qTab.add(updFb);
 
        updQBtn.addActionListener(e -> {
            try {
                int sid = Integer.parseInt(updIdF.getText().trim());
                int yr  = Integer.parseInt(updYrF.getText().trim());
                boolean found = false;
                for (BorrowRecord r : librarySystem.waitingQueue.borrowRecords) {
                    if (r.member.id == sid) { r.member.year = yr; found = true; break; }
                }
                if (found) {
                    // Rebuild heap after priority change
                    for (int i = librarySystem.waitingQueue.borrowRecords.size()/2 - 1; i >= 0; i--)
                        librarySystem.waitingQueue.max_haep(librarySystem.waitingQueue.borrowRecords, i);
                    updFb.setForeground(ACCENT_GREEN);
                    updFb.setText("✅ Priority updated for Student " + sid + " → Year " + yr);
                } else {
                    updFb.setForeground(ACCENT_RED);
                    updFb.setText("❌ Student not found in waiting queue.");
                }
            } catch (Exception ex) { updFb.setForeground(ACCENT_RED); updFb.setText("⚠ Invalid input"); }
        });
 
        qTab.setPreferredSize(new Dimension(440, qy + 120));
        tabs.addTab("⏳ Waiting Queue", wrapScrollDark(qTab));
 
        outer.add(tabs, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              SEARCH RESULTS PANEL
    // ═══════════════════════════════════════════════════════════════
    static void showSearchResults(String query, JPanel contentArea, JPanel[] currentView) {
        ArrayList<Book> results = new ArrayList<>();
        collectAllBooks(librarySystem.bookTree.rootOfbook, results);
        ArrayList<Book> filtered = new ArrayList<>();
        for (Book b : results) {
            if (b.nameOfbook.toLowerCase().contains(query.toLowerCase())
             || String.valueOf(b.isbn).equals(query)) {
                filtered.add(b);
            }
        }
 
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DEEP);
        JLabel title = createLabel("🔍  Search Results for: \"" + query + "\"  (" + filtered.size() + " found)", 16, Font.BOLD, ACCENT_BLUE);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        panel.add(title, BorderLayout.NORTH);
 
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        grid.setBackground(BG_DEEP);
        if (filtered.isEmpty()) {
            JLabel none = createLabel("❌  No books found matching your search.", 14, Font.PLAIN, TEXT_MUTED);
            none.setBorder(new EmptyBorder(30, 20, 0, 0));
            grid.add(none);
        } else {
            for (Book b : filtered) grid.add(createBookCard(b));
        }
 
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        panel.add(scroll, BorderLayout.CENTER);
 
        currentView[0] = panel;
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              SIDEBAR BUILDERS
    // ═══════════════════════════════════════════════════════════════
    static void buildStudentSidebar(SlidingSidebar sidebar, JPanel contentArea, JPanel[] cv, JFrame frame) {
        sidebar.clearMenuItems();
        int notifCount = notificationsStore.containsKey(loggedMember.id)
                         ? notificationsStore.get(loggedMember.id).size() : 0;
        String notifLabel = notifCount > 0 ? "Notifications  [" + notifCount + "]" : "Notifications";
        addSidebarItem(sidebar, ICO_BOOK,    "Library Catalog",    () -> switchView(contentArea, cv, createBookCatalogPanel()));
        addSidebarItem(sidebar, ICO_BORROW,  "Borrow / Return",    () -> switchView(contentArea, cv, createBorrowReturnPanel()));
        addSidebarItem(sidebar, ICO_RECORDS, "My Borrowed Books",  () -> switchView(contentArea, cv, createMyBooksPanel()));
        addSidebarItem(sidebar, ICO_BELL,    notifLabel,           () -> switchView(contentArea, cv, createNotificationsPanel()));
        addSidebarItem(sidebar, ICO_PROFILE, "Edit Profile",       () -> switchView(contentArea, cv, createEditProfilePanel()));
        addSidebarItem(sidebar, ICO_RETURN,  "Extend Return Date", () -> switchView(contentArea, cv, createExtendDatePanel()));
        addSidebarItem(sidebar, ICO_CHART,   "Library Analytics",  () -> switchView(contentArea, cv, createAnalyticsDashboardPanel()));
        sidebar.buildUI();
    }
 
    static void buildAdminSidebar(SlidingSidebar sidebar, JPanel contentArea, JPanel[] cv, JFrame frame) {
        sidebar.clearMenuItems();
        addSidebarItem(sidebar, ICO_CHART,   "Analytics Dashboard", () -> switchView(contentArea, cv, createAnalyticsDashboardPanel()));
        addSidebarItem(sidebar, ICO_BOOK,    "Library Catalog",     () -> switchView(contentArea, cv, createBookCatalogPanel()));
        addSidebarItem(sidebar, ICO_GEAR,    "Manage Books",        () -> switchView(contentArea, cv, createAdminManageBooksPanel()));
        addSidebarItem(sidebar, ICO_TREE,    "Tree Visualizer",     () -> switchView(contentArea, cv, createTreeVisualizerPanel()));
        addSidebarItem(sidebar, ICO_RECORDS, "All Borrow Records",  () -> switchView(contentArea, cv, createAllRecordsPanel()));
        addSidebarItem(sidebar, ICO_PROFILE, "Admin Profile",       () -> switchView(contentArea, cv, createEditProfilePanel()));
        sidebar.buildUI();
    }
 
    static void addSidebarItem(SlidingSidebar sb, String icon, String label, Runnable action) {
        sb.addMenuItem(icon, label, action);
    }
 
    static void switchView(JPanel contentArea, JPanel[] cv, JPanel newPanel) {
        cv[0] = newPanel;
        contentArea.removeAll();
        contentArea.add(newPanel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              ADMIN: ALL RECORDS PANEL
    // ═══════════════════════════════════════════════════════════════
    static JPanel createAllRecordsPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_DEEP);
 
        JLabel title = createLabel("📋  All Borrow Records", 20, Font.BOLD, TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(20, 20, 10, 0));
        outer.add(title, BorderLayout.NORTH);
 
        String[] cols = {"Member ID", "Member Name", "Book Title", "ISBN", "Borrow Date", "Return Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (BorrowRecord r : librarySystem.activeRecords) {
            model.addRow(new Object[]{
                r.member.id, r.member.name, r.book.nameOfbook, r.book.isbn,
                r.borrowDate, r.returnDate, r.isReturned ? "✅ Returned" : "📤 Borrowed"
            });
        }
        for (BorrowRecord r : librarySystem.waitingQueue.borrowRecords) {
            model.addRow(new Object[]{
                r.member.id, r.member.name, r.book.nameOfbook, r.book.isbn,
                "—", "—", "⏳ Waiting"
            });
        }
 
        JTable table = new JTable(model);
        styleDarkTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.setBorder(new EmptyBorder(12, 16, 16, 16));
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }
 
    // ═══════════════════════════════════════════════════════════════
    //              UTILITY HELPERS
    // ═══════════════════════════════════════════════════════════════
    static JLabel createLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }
 
    static void drawCenteredString(Graphics2D g2, String s, int w, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, (w - fm.stringWidth(s)) / 2, y);
    }
 
    static void collectAllBooks(Node node, ArrayList<Book> list) {
        if (node == null) return;
        collectAllBooks(node.left, list);
        list.add(node.data);
        collectAllBooks(node.right, list);
    }
 
    static JPanel createStatCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                // Left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(170, 100));
        JLabel ic = new JLabel(icon, SwingConstants.CENTER);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        ic.setBounds(10, 10, 50, 36);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(TEXT_PRIMARY);
        val.setBounds(70, 12, 90, 32);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXT_MUTED);
        lbl.setBounds(10, 58, 155, 18);
        card.add(ic); card.add(val); card.add(lbl);
        return card;
    }
 
    static JPanel wrapInCard(JComponent comp, String label) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lbl = createLabel(label, 12, Font.BOLD, TEXT_MUTED);
        card.add(lbl, BorderLayout.NORTH);
        card.add(comp, BorderLayout.CENTER);
        return card;
    }
 
    static JPanel createInfoBlock(String k1, String v1, String k2, String v2) {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 8));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 4, 8, 4));
        p.add(createLabel(k1, 11, Font.BOLD, TEXT_MUTED));
        p.add(createLabel(v1, 13, Font.BOLD, TEXT_PRIMARY));
        p.add(createLabel(k2, 11, Font.BOLD, TEXT_MUTED));
        p.add(createLabel(v2, 13, Font.BOLD, TEXT_PRIMARY));
        return p;
    }
 
    static void styleDarkTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(34);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(0x3A3A70));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        JTableHeader th = table.getTableHeader();
        th.setBackground(BG_PANEL);
        th.setForeground(ACCENT_BLUE);
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
    }
 
    static JScrollPane wrapScrollDark(JComponent comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        return sp;
    }
 
    static JScrollPane wrapScrollDark2(JComponent comp) {
        return wrapScrollDark(comp);
    }
 
    static JButton findHamburger(JPanel header) {
        for (Component c : header.getComponents()) {
            if (c instanceof JButton && "hamburger".equals(((JButton)c).getName())) return (JButton)c;
        }
        return null;
    }
 
    static JTextField findSearchBar(JPanel header) {
        for (Component c : header.getComponents()) {
            if (c instanceof JTextField && "searchbar".equals(((JTextField)c).getName())) return (JTextField)c;
        }
        return null;
    }
 
    // ─────────────────────────────────────────────────────────────
    //                    ANIMATIONS
    // ─────────────────────────────────────────────────────────────
    static void animateFadeIn(JFrame frame) {
        frame.setOpacity(0f);
        javax.swing.Timer t = new javax.swing.Timer(16, null);
        final float[] op = {0f};
        t.addActionListener(e -> {
            op[0] += 0.06f;
            if (op[0] >= 1f) { op[0] = 1f; t.stop(); }
            frame.setOpacity(op[0]);
        });
        t.start();
    }
 
    static void animateFadeOut(JFrame frame, Runnable after) {
        javax.swing.Timer t = new javax.swing.Timer(16, null);
        final float[] op = {1f};
        t.addActionListener(e -> {
            op[0] -= 0.08f;
            if (op[0] <= 0f) { op[0] = 0f; t.stop(); SwingUtilities.invokeLater(after); }
            try { frame.setOpacity(op[0]); } catch (Exception ex) {}
        });
        t.start();
    }
 
    static void animateSidebar(JPanel sidebar, int from, int to) {
        javax.swing.Timer t = new javax.swing.Timer(12, null);
        final int[] w = {from};
        int step = (to > from) ? 16 : -16;
        t.addActionListener(e -> {
            w[0] += step;
            boolean done = (to > from) ? w[0] >= to : w[0] <= to;
            if (done) { w[0] = to; t.stop(); }
            sidebar.setPreferredSize(new Dimension(w[0], 0));
            sidebar.revalidate();
        });
        t.start();
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: AVL TREE CANVAS
    // ═══════════════════════════════════════════════════════════════
    static class AVLTreeCanvas extends JPanel {
        Node root;
        boolean isHeap;
 
        AVLTreeCanvas(Node root, boolean isHeap) {
            this.root = root;
            this.isHeap = isHeap;
            setBackground(new Color(0x09091A));
            setPreferredSize(new Dimension(1000, 600));
        }
 
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (root == null) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                g2.drawString("AVL Tree is empty.", 40, 60);
            } else {
                drawNode(g2, root, getWidth() / 2, 60, getWidth() / 4, 0);
            }
            g2.dispose();
        }
 
        void drawNode(Graphics2D g2, Node node, int x, int y, int hGap, int depth) {
            if (node == null) return;
            int r = 28;
            // Left child
            if (node.left != null) {
                int lx = x - hGap, ly = y + 80;
                drawEdge(g2, x, y, lx, ly, r);
                drawNode(g2, node.left, lx, ly, hGap / 2, depth + 1);
            }
            // Right child
            if (node.right != null) {
                int rx = x + hGap, ry = y + 80;
                drawEdge(g2, x, y, rx, ry, r);
                drawNode(g2, node.right, rx, ry, hGap / 2, depth + 1);
            }
            // Node circle
            GradientPaint gp = new GradientPaint(x-r, y-r, NODE_BOOK, x+r, y+r, ACCENT_PURPLE);
            g2.setPaint(gp);
            g2.fillOval(x - r, y - r, r * 2, r * 2);
            g2.setColor(NODE_STROKE);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x - r, y - r, r * 2, r * 2);
            // ISBN label
            g2.setColor(TEXT_PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String label = String.valueOf(node.data.isbn);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, x - fm.stringWidth(label)/2, y + 4);
            // Title below
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            String s = node.data.nameOfbook.length() > 12 ? node.data.nameOfbook.substring(0,12)+"…" : node.data.nameOfbook;
            g2.drawString(s, x - fm.stringWidth(s)/2, y + r + 14);
        }
 
        void drawEdge(Graphics2D g2, int px, int py, int cx, int cy, int r) {
            double angle = Math.atan2(cy - py, cx - px);
            int sx = (int)(px + r * Math.cos(angle));
            int sy = (int)(py + r * Math.sin(angle));
            int ex = (int)(cx - r * Math.cos(angle));
            int ey = (int)(cy - r * Math.sin(angle));
            g2.setColor(new Color(0x3A3A70));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(sx, sy, ex, ey);
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: MAX-HEAP TREE CANVAS
    // ═══════════════════════════════════════════════════════════════
    static class HeapTreeCanvas extends JPanel {
        ArrayList<BorrowRecord> heap;
 
        HeapTreeCanvas(ArrayList<BorrowRecord> heap) {
            this.heap = heap;
            setBackground(new Color(0x09091A));
            setPreferredSize(new Dimension(1000, 600));
        }
 
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (heap == null || heap.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                g2.drawString("Waiting queue is empty.", 40, 60);
            } else {
                drawHeapNode(g2, 0, getWidth() / 2, 60, getWidth() / 4);
            }
            g2.dispose();
        }
 
        void drawHeapNode(Graphics2D g2, int i, int x, int y, int hGap) {
            if (i >= heap.size()) return;
            int r = 30;
            int left  = 2*i+1, right = 2*i+2;
            if (left < heap.size()) {
                int lx = x - hGap, ly = y + 90;
                g2.setColor(new Color(0x3A2050));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(x, y + r, lx, ly - r);
                drawHeapNode(g2, left, lx, ly, Math.max(40, hGap/2));
            }
            if (right < heap.size()) {
                int rx = x + hGap, ry = y + 90;
                g2.setColor(new Color(0x3A2050));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(x, y + r, rx, ry - r);
                drawHeapNode(g2, right, rx, ry, Math.max(40, hGap/2));
            }
            BorrowRecord rec = heap.get(i);
            GradientPaint gp = new GradientPaint(x-r, y-r, new Color(0x8B0000), x+r, y+r, NODE_HEAP);
            g2.setPaint(gp);
            g2.fillOval(x - r, y - r, r*2, r*2);
            g2.setColor(new Color(0xFF8080));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x - r, y - r, r*2, r*2);
            g2.setColor(TEXT_PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String yr = "Yr " + rec.member.year;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(yr, x - fm.stringWidth(yr)/2, y - 4);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            String nm = rec.member.name.length() > 10 ? rec.member.name.substring(0,10)+"…" : rec.member.name;
            g2.drawString(nm, x - fm.stringWidth(nm)/2, y + 10);
            // Notification icon
            if (rec.wantsNotification) {
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
                g2.drawString("🔔", x + r - 16, y - r + 14);
            }
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: PIE CHART PANEL
    // ═══════════════════════════════════════════════════════════════
    static class PieChartPanel extends JPanel {
        int available, borrowed;
        PieChartPanel(int available, int borrowed) {
            this.available = available; this.borrowed = borrowed;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int total = available + borrowed;
            if (total == 0) { g2.setColor(TEXT_MUTED); g2.drawString("No data", 30, 40); g2.dispose(); return; }
            int cx = getWidth()/2, cy = getHeight()/2 - 10, r = Math.min(cx, cy) - 20;
            double avAngle = 360.0 * available / total;
            g2.setColor(ACCENT_BLUE);
            g2.fillArc(cx-r, cy-r, r*2, r*2, 0, (int)avAngle);
            g2.setColor(ACCENT_RED);
            g2.fillArc(cx-r, cy-r, r*2, r*2, (int)avAngle, 360 - (int)avAngle);
            // Legend
            int ly = getHeight() - 44;
            g2.setColor(ACCENT_BLUE); g2.fillRect(cx-90, ly, 14, 14);
            g2.setColor(TEXT_PRIMARY); g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString("Available (" + available + ")", cx-70, ly+12);
            g2.setColor(ACCENT_RED); g2.fillRect(cx+10, ly, 14, 14);
            g2.setColor(TEXT_PRIMARY); g2.drawString("Borrowed (" + borrowed + ")", cx+30, ly+12);
            g2.dispose();
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: BAR CHART PANEL
    // ═══════════════════════════════════════════════════════════════
    static class BarChartPanel extends JPanel {
        ArrayList<Book> books;
        BarChartPanel(ArrayList<Book> books) {
            this.books = books;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (books.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int maxCopies = 1;
            for (Book b : books) if (b.numOfCopyBook > maxCopies) maxCopies = b.numOfCopyBook;
            int n = Math.min(books.size(), 7);
            int bw = (getWidth() - 60) / n - 10;
            int chartH = getHeight() - 60;
            Color[] palette = {ACCENT_BLUE, ACCENT_PURPLE, ACCENT_GREEN, ACCENT_RED, ACCENT_GOLD,
                               new Color(0x00CED1), new Color(0xFF8C00)};
            for (int i = 0; i < n; i++) {
                Book b = books.get(i);
                int barH = (int)((double)b.numOfCopyBook / maxCopies * (chartH - 30));
                int bx = 30 + i * (bw + 10);
                int by = chartH - barH;
                GradientPaint gp = new GradientPaint(bx, by, palette[i % palette.length], bx, chartH, palette[i % palette.length].darker());
                g2.setPaint(gp);
                g2.fillRoundRect(bx, by, bw, barH, 6, 6);
                // Value label
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.drawString(String.valueOf(b.numOfCopyBook), bx + bw/2 - 5, by - 4);
                // Book name
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                String s = b.isbn + "";
                g2.drawString(s, bx + bw/2 - g2.getFontMetrics().stringWidth(s)/2, chartH + 14);
            }
            // Axis
            g2.setColor(BORDER_COLOR);
            g2.drawLine(20, chartH, getWidth()-10, chartH);
            g2.dispose();
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: SLIDING SIDEBAR
    // ═══════════════════════════════════════════════════════════════
    static class SlidingSidebar extends JPanel {
        boolean isStudent;
        java.util.List<Object[]> menuItems = new ArrayList<>();
 
        SlidingSidebar(boolean isStudent) {
            this.isStudent = isStudent;
            setLayout(new BorderLayout());
            setOpaque(false);
        }
 
        void clearMenuItems() { menuItems.clear(); }
        void addMenuItem(String icon, String label, Runnable action) {
            menuItems.add(new Object[]{icon, label, action});
        }
 
        void buildUI() {
            removeAll();
            JPanel bg = new JPanel(null) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    GradientPaint gp = new GradientPaint(0, 0, SIDEBAR_BG, 0, getHeight(), new Color(0x0D0D25));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(BORDER_COLOR);
                    g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                    g2.dispose();
                }
            };
            bg.setLayout(new BoxLayout(bg, BoxLayout.Y_AXIS));
            bg.setOpaque(false);
            bg.setBorder(new EmptyBorder(20, 0, 20, 0));
 
            JLabel role = createLabel("  " + (isStudent ? "👤 Student" : "👑 Admin"), 13, Font.BOLD,
                isStudent ? ACCENT_GREEN : ACCENT_GOLD);
            role.setBorder(new EmptyBorder(0, 16, 16, 0));
            role.setAlignmentX(LEFT_ALIGNMENT);
            bg.add(role);
 
            JSeparator sep = new JSeparator();
            sep.setForeground(BORDER_COLOR);
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            bg.add(sep);
            bg.add(Box.createVerticalStrut(12));
 
            for (Object[] item : menuItems) {
                JButton btn = createSidebarButton((String)item[0], (String)item[1], (Runnable)item[2]);
                btn.setAlignmentX(LEFT_ALIGNMENT);
                btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                bg.add(btn);
                bg.add(Box.createVerticalStrut(4));
            }
 
            add(bg, BorderLayout.CENTER);
            revalidate(); repaint();
        }
 
        JButton createSidebarButton(String icon, String label, Runnable action) {
            JButton btn = new JButton(icon + "  " + label) {
                boolean hovered = false;
                { setOpaque(false); setContentAreaFilled(false); setBorderPainted(false);
                  setFocusPainted(false); setHorizontalAlignment(SwingConstants.LEFT);
                  setBorder(new EmptyBorder(10, 16, 10, 16));
                  setFont(new Font("Segoe UI", Font.PLAIN, 13));
                  setForeground(TEXT_MUTED);
                  setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                  addMouseListener(new MouseAdapter() {
                      public void mouseEntered(MouseEvent e) { hovered=true; setForeground(TEXT_PRIMARY); repaint(); }
                      public void mouseExited(MouseEvent e)  { hovered=false; setForeground(TEXT_MUTED); repaint(); }
                  }); }
                @Override protected void paintComponent(Graphics g) {
                    if (hovered) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(new Color(0x2A2A55));
                        g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 10, 10);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            btn.addActionListener(e -> action.run());
            return btn;
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: GLOW BUTTON
    // ═══════════════════════════════════════════════════════════════
    static class GlowButton extends JButton {
        Color accent;
        boolean glowing = false;
 
        GlowButton(String text, Color accent) {
            super(text);
            this.accent = accent;
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { glowing=true; repaint(); }
                public void mouseExited(MouseEvent e)  { glowing=false; repaint(); }
            });
        }
 
        void setGlowing(boolean g) { this.glowing = g; repaint(); }
 
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = glowing ? accent : accent.darker().darker();
            GradientPaint gp = new GradientPaint(0, 0, base, 0, getHeight(), base.darker());
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            if (glowing) {
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: ROUNDED TEXT FIELD
    // ═══════════════════════════════════════════════════════════════
    static class RoundedTextField extends JTextField {
        String placeholder;
        boolean showingPlaceholder = false;
 
        RoundedTextField(String placeholder) {
            this.placeholder = placeholder;
            setBackground(BG_PANEL);
            setCaretColor(TEXT_PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setOpaque(false);
 
            // Show placeholder only when truly empty
            if (placeholder != null && !placeholder.isEmpty()) {
                super.setText(placeholder);
                setForeground(TEXT_MUTED);
                showingPlaceholder = true;
            } else {
                setForeground(TEXT_PRIMARY);
                showingPlaceholder = false;
            }
 
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (showingPlaceholder) {
                        RoundedTextField.super.setText("");
                        setForeground(TEXT_PRIMARY);
                        showingPlaceholder = false;
                    }
                }
                public void focusLost(FocusEvent e) {
                    if (RoundedTextField.this.getText().isEmpty()) {
                        RoundedTextField.this.setText(placeholder);
                        setForeground(TEXT_MUTED);
                        showingPlaceholder = true;
                    }
                }
            });
        }
 
        // Set a real value (not placeholder)
        public void setRealText(String text) {
            super.setText(text);
            setForeground(TEXT_PRIMARY);
            showingPlaceholder = false;
        }

        // Clear contents and restore placeholder if configured
        public void clearOnFocus() {
            setText("");
        }
 
        @Override public String getText() {
            return showingPlaceholder ? "" : super.getText();
        }
 
        @Override public void setText(String t) {
            if (t == null || t.isEmpty()) {
                if (placeholder != null && !placeholder.isEmpty()) {
                    super.setText(placeholder);
                    setForeground(TEXT_MUTED);
                    showingPlaceholder = true;
                } else {
                    super.setText("");
                    setForeground(TEXT_PRIMARY);
                    showingPlaceholder = false;
                }
            } else {
                super.setText(t);
                setForeground(TEXT_PRIMARY);
                showingPlaceholder = false;
            }
        }
 
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_PANEL);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(isFocusOwner() ? ACCENT_BLUE : BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: ROUNDED PASSWORD FIELD
    // ═══════════════════════════════════════════════════════════════
    static class RoundedPasswordField extends JPasswordField {
        String placeholder;
        boolean showingPlaceholder = false;
 
        RoundedPasswordField(String ph) {
            this.placeholder = ph;
            setEchoChar((char)0);
            super.setText(ph);
            setForeground(TEXT_MUTED);
            setBackground(BG_PANEL);
            setCaretColor(TEXT_PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setOpaque(false);
            showingPlaceholder = true;
 
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (showingPlaceholder) {
                        RoundedPasswordField.this.setEchoChar('●');
                        RoundedPasswordField.this.setText("");
                        RoundedPasswordField.this.setForeground(TEXT_PRIMARY);
                        showingPlaceholder = false;
                    }
                }
                public void focusLost(FocusEvent e) {
                    if (RoundedPasswordField.this.getPassword().length == 0) {
                        RoundedPasswordField.this.setEchoChar((char)0);
                        RoundedPasswordField.this.setText(ph);
                        RoundedPasswordField.this.setForeground(TEXT_MUTED);
                        showingPlaceholder = true;
                    }
                }
            });
        }
 
        @Override public char[] getPassword() {
            if (showingPlaceholder) return new char[0];
            return super.getPassword();
        }
 
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_PANEL);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(isFocusOwner() ? ACCENT_BLUE : BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: AVATAR CIRCLE PANEL
    // ═══════════════════════════════════════════════════════════════
    static class AvatarPanel extends JPanel {
        String initials;
        BufferedImage img;
 
        AvatarPanel(String name) {
            initials = name != null && !name.isEmpty() ? String.valueOf(name.charAt(0)).toUpperCase() : "?";
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Click to change avatar");
        }
        void setImage(BufferedImage img) { this.img = img; }
 
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight());
            g2.setClip(new Ellipse2D.Float(0, 0, d, d));
            if (img != null) {
                g2.drawImage(img, 0, 0, d, d, null);
            } else {
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_BLUE, d, d, ACCENT_PURPLE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, d, d);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, d / 2));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (d - fm.stringWidth(initials))/2, (d + fm.getAscent() - fm.getDescent())/2);
            }
            g2.setClip(null);
            g2.setColor(ACCENT_BLUE);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(1, 1, d-2, d-2);
            g2.dispose();
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: ROUNDED BORDER
    // ═══════════════════════════════════════════════════════════════
    static class RoundedBorder extends AbstractBorder {
        int radius;
        Color color;
        RoundedBorder(int radius, Color color) { this.radius = radius; this.color = color; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
            g2.dispose();
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: DARK SCROLLBAR UI
    // ═══════════════════════════════════════════════════════════════
    static class DarkScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(0x3A3A70);
            trackColor = new Color(0x13132B);
        }
        @Override protected JButton createDecreaseButton(int o) { return createZeroSizeButton(); }
        @Override protected JButton createIncreaseButton(int o) { return createZeroSizeButton(); }
        JButton createZeroSizeButton() {
            JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x+2, r.y+2, r.width-4, r.height-4, 8, 8);
            g2.dispose();
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }
 
    // ═══════════════════════════════════════════════════════════════
    //           COMPONENT: WRAP LAYOUT (for book card grid)
    // ═══════════════════════════════════════════════════════════════
    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        @Override public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }
        @Override public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, false);
        }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int maxWidth = target.getWidth();
                if (maxWidth == 0) maxWidth = Integer.MAX_VALUE;
                int n = target.getComponentCount();
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0, rowHeight = 0;
                Insets insets = target.getInsets();
                for (int i = 0; i < n; i++) {
                    Component c = target.getComponent(i);
                    if (c.isVisible()) {
                        Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                        if (rowWidth + d.width + getHgap() > maxWidth - insets.left - insets.right && rowWidth > 0) {
                            dim.width = Math.max(dim.width, rowWidth);
                            dim.height += rowHeight + getVgap();
                            rowWidth = 0; rowHeight = 0;
                        }
                        rowWidth += d.width + getHgap();
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight + insets.top + insets.bottom + getVgap() * 2;
                return dim;
            }
        }
    }

    // --- ADDED: Professional Eye Button Helper ---
    static JButton createEyeButton(RoundedPasswordField field) {
        JButton btn = new JButton("\uD83D\uDC41"); // Eye emoji
        btn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
        btn.setForeground(TEXT_MUTED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            if (field.getEchoChar() == '\u25CF') {
                field.setEchoChar((char)0);
                btn.setText("\uD83D\uDD12"); // Lock emoji
            } else {
                field.setEchoChar('\u25CF');
                btn.setText("\uD83D\uDC41"); // Eye emoji
            }
        });
        return btn;
    }
}