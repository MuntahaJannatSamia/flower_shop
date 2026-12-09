import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;

//parent  class
class Flower{
    private String name;          
    private double price;
    private int stock;

      private Color petalColor;  
    private Color centerColor;
    private int petals;

    private Image image;
   

     public Flower(String name, double price, int stock,
                  Color petalColor, Color centerColor,
                  int petals, String imagePath) {
           this.name = name;
        this.price = price;
        this.stock = stock;
        this.petalColor = petalColor;
        this.centerColor = centerColor;
        this.petals = petals;

           this.image = loadImage(imagePath);
     }
         
         // removes solid/light background around the flower so only the flower shows
    private static BufferedImage removeBackground(Image img) {
        if (img == null) return null;
        int w = img.getWidth(null);
        int h = img.getHeight(null);
        if (w <= 0 || h <= 0) return null;

        BufferedImage src = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = src.createGraphics();
        g2.drawImage(img, 0, 0, null);
        g2.dispose();

                // Sample top-left corner pixel as the background color
        int bgRgb = src.getRGB(0, 0);
        int bgR = (bgRgb >> 16) & 0xFF;
        int bgG = (bgRgb >> 8) & 0xFF;
        int bgB = bgRgb & 0xFF;

        int tolerance = 35; // handles slight JPEG compression artifacts around edges

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                if (a == 0) continue;

                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                int dr = Math.abs(r - bgR);
                int dg = Math.abs(g - bgG);
                int db = Math.abs(b - bgB);

                if (dr <= tolerance && dg <= tolerance && db <= tolerance) {
                    int maxDiff = Math.max(dr, Math.max(dg, db));
                    if (maxDiff <= tolerance / 2) {
                        src.setRGB(x, y, 0x00000000); // transparent
                    } else {
                        // soft edge blend so borders don't look jagged
                        float ratio = (float) (maxDiff - tolerance / 2) / (tolerance / 2f);
                        int newAlpha = Math.max(0, Math.min(255, Math.round(ratio * 255)));
                        src.setRGB(x, y, (newAlpha << 24) | (r << 16) | (g << 8) | b);
                    }
                }
            }
        }
        return src;
    }

    // looks inside the classpath first, then searches for ./images on disk
    private static Image loadImage(String path) {
        String cleanPath = path.startsWith("/") ? path.substring(1) : path;

        java.net.URL url = Flower.class.getResource(path);
        if (url == null) {
            url = Flower.class.getClassLoader().getResource(cleanPath);
        }

        Image img = null;
        if (url != null) {
            try {
                img = ImageIO.read(url);
            } catch (Exception ignored) { }
            if (img == null) img = new ImageIcon(url).getImage();
        } else {
            java.io.File dir = new java.io.File(".").getAbsoluteFile();
            for (int i = 0; i < 4 && dir != null; i++) {
                java.io.File candidate = new java.io.File(dir, cleanPath);
                if (candidate.exists()) {
                    try {
                        img = ImageIO.read(candidate);
                    } catch (Exception ignored) { }
                    if (img == null) img = new ImageIcon(candidate.getAbsolutePath()).getImage();
                    break;
                }
                dir = dir.getParentFile();
            }
        }

        if (img != null) {
            MediaTracker tracker = new MediaTracker(new JPanel());
            tracker.addImage(img, 0);
            try {
                tracker.waitForID(0);
            } catch (InterruptedException ignored) { }

            BufferedImage clean = removeBackground(img);
            if (clean != null) {
                return clean;
            }
        }

        System.out.println("Image not found or invalid: " + path);
        return null;                                         // falls back to the drawn flower
    }
    // getters (the only way to read private data)
    public String getName() {
        return name; }  
    public double getPrice() { 
        return price; }
    public int getStock() {
        return stock; }
    public Color getPetalColor() { 
        return petalColor; }
    
     // methods that safely change private data
    public void reduceStock(int qty) {
        stock -= qty; 
    }
    public void addStock(int qty) { 
        stock += qty;
    }
     // draws this flower on the preview (every child inherits this)
    public void draw(Graphics2D g, int cx, int cy, int size) {
        if (image != null) {
            int iw = image.getWidth(null), ih = image.getHeight(null);
            if (iw > 0 && ih > 0) {
                double scale = (double) size / Math.max(iw, ih);   // keep the photo's proportions
                int dw = (int) (iw * scale), dh = (int) (ih * scale);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(image, cx - dw / 2, cy - dh / 2, dw, dh, null);
                return;
            }
        }
        double w = Math.max(0.12, Math.min(0.4, 2.2 / petals)) * size;
        AffineTransform old = g.getTransform();
        for (int i = 0; i < petals; i++) {
            g.rotate(2 * Math.PI * i / petals, cx, cy);
            Ellipse2D petal = new Ellipse2D.Double(cx - w / 2, cy - size / 2.0, w, size / 2.0);
            g.setColor(petalColor);
            g.fill(petal);
            g.setColor(petalColor.darker());
            g.draw(petal);
            g.setTransform(old);
        }
        double r = size * (petals > 10 ? 0.22 : 0.15);
        g.setColor(centerColor);
        g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
    }
}
//child classes
class Daisy extends Flower {
    public Daisy() {
        super("Daisy", 40.00, 35, Color.WHITE,
                new Color(0xFFD54F), 12, "/images/Daisy.jpg");
    }
}

class PinkRose extends Flower {
    public PinkRose() {
        super("Pink Rose", 120.00, 40,
                new Color(0xF06292), new Color(0xC2185B),
                8, "/images/Pink rose.jpg");
    }
}

class RedRose extends Flower {
    public RedRose() {
        super("Red Rose", 90.00, 40,
                new Color(0xD32F2F), new Color(0x7F0000),
                8, "/images/Red rose.jpg");
    }
}

class Sunflower extends Flower {
    public Sunflower() {
        super("Sunflower", 80.00, 20,
                new Color(0xFFC107), new Color(0x5D4037),
                14, "/images/Sunflower.jpg");
    }
}

class Tulip extends Flower {
    public Tulip() {
        super("Tulip", 120.00, 30,
                new Color(0xFF7043), new Color(0xFFE0B2),
                5, "/images/Tulip.jpg");
    }
}

class Lily extends Flower {
    public Lily() {
        super("Lily", 120.00, 25,
                new Color(0xBA68C8), new Color(0xFFEB3B),
                6, "/images/Lily.jpg");
    }
}
// main Shop class
public class FlowerShop {

    // colours and fonts
    static final Color BG    = new Color(0xFFF0F5);
    static final Color PINK  = new Color(0xE75480);
    static final Color DARK  = new Color(0x5A2A3C);
    static final Color GREEN = new Color(0x6B9080);
    static final Font TITLE  = new Font("Serif", Font.BOLD, 28);
    static final Font HEAD   = new Font("Serif", Font.BOLD, 18);
    static final Font TEXT   = new Font("SansSerif", Font.PLAIN, 14);

    // shop data
    String[] wrapNames = {"Kraft Paper", "Satin Ribbon", "Luxury Box"};
    double[] wrapPrices = {50.00, 100.00, 250.00};
    Color[] wrapColors = {new Color(0xC8A27A), new Color(0xFDE2EC), DARK};
  double cardPrice = 30.00;


    ArrayList<Flower> flowers = new ArrayList<>();
    LinkedHashMap<Integer, Integer> bouquet = new LinkedHashMap<>(); // flower index -> quantity
    boolean bouquetCreated = false;

    // screen parts
    JFrame frame;
    JComboBox<String> wrapBox;
    JTextArea cardArea;
    DefaultTableModel model;
    JTable table;
    JSpinner qtySpinner;
    JTextArea billArea;
    BouquetView view;
     public FlowerShop() {
        flowers.add(new Daisy());
        flowers.add(new PinkRose());
        flowers.add(new RedRose());
        flowers.add(new Sunflower());
        flowers.add(new Tulip());
        flowers.add(new Lily());

        frame = new JFrame("Petal & Co. Flower Shop");
        frame.setSize(1250, 720);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout(10, 10));
JLabel title = new JLabel("\u2740 Petal & Co. Flower Shop \u2740", JLabel.CENTER);
        title.setFont(TITLE);
        title.setForeground(PINK);
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        frame.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.insets = new Insets(0, 6, 0, 6);
         g.gridx = 0; g.weightx = 0.22;
        center.add(buildStep1(), g);
        g.gridx = 1; g.weightx = 0.38;
        center.add(buildStep2(), g);
        g.gridx = 2; g.weightx = 0.40;
        center.add(buildRightSide(), g);

        frame.add(center, BorderLayout.CENTER);
        refresh();
        frame.setVisible(true);
    }
    // ---------- helpers ----------
    static String bdt(double amount) {
        return String.format("%,.0f BDT", amount);
    }
    JPanel makePanel(String heading) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
               BorderFactory.createLineBorder(PINK, 2),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JLabel h = new JLabel(heading, JLabel.CENTER);
          h.setFont(HEAD);
        h.setForeground(DARK);
        p.add(h, BorderLayout.NORTH);
        return p;
    }
     JButton makeButton(String text, Color color, ActionListener action) {
        JButton b = new JButton(text);
           b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        return b;
    }
      JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
       // ---------- STEP 1: create the bouquet ----------
    JPanel buildStep1() {
        JPanel p = makePanel("Step 1: Create Bouquet");
        JPanel form = new JPanel();
           form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);

        form.add(makeLabel("Choose wrapping"));
        form.add(Box.createVerticalStrut(5));
         wrapBox = new JComboBox<>(wrapNames);
        wrapBox.setAlignmentX(Component.LEFT_ALIGNMENT);
         wrapBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        wrapBox.addActionListener(e -> updateBill());
          form.add(wrapBox);
        form.add(Box.createVerticalStrut(15));
            form.add(makeLabel("Personal card message (optional)"));
        form.add(Box.createVerticalStrut(5));
          cardArea = new JTextArea(4, 15);
        cardArea.setFont(TEXT);
        cardArea.setBackground(BG);
        cardArea.setLineWrap(true);
           cardArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { updateBill(); }
            public void removeUpdate(DocumentEvent e)  { updateBill(); }
            public void changedUpdate(DocumentEvent e) { updateBill(); }
        }); 
         JScrollPane sp = new JScrollPane(cardArea);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
          form.add(sp);
        form.add(Box.createVerticalStrut(20));
          JButton create = makeButton("Create Bouquet", PINK, e -> createBouquet());
        create.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(create);
          p.add(form, BorderLayout.CENTER);
        return p;
    }
    
    // ---------- STEP 2: select flowers ----------
    JPanel buildStep2() {
        JPanel p = makePanel("Step 2: Select Flowers");

        String[] cols = {"Flower", "Price", "Stock"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(TEXT);
        table.setBackground(BG);
        table.setSelectionBackground(new Color(0xF8BBD0));
        table.setSelectionForeground(DARK);
        table.getTableHeader().setBackground(PINK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        // centre the text, show a colour dot beside each flower,
        // and show low stock (5 or less) in red
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                setHorizontalAlignment(CENTER);
                setIcon(null);
                if (flowers.get(row).getStock() <= 5) setForeground(Color.RED);
                else setForeground(DARK);
                return this;
            }
        };
         for (int i = 0; i < cols.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
         JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
        row.setBackground(Color.WHITE);
        row.add(makeLabel("Qty:"));
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        row.add(qtySpinner);
         row.add(makeButton("Add", GREEN, e -> addFlower()));
        row.add(makeButton("Remove", DARK, e -> removeFlower()));
        row.add(makeButton("Restock +10", PINK, e -> restock()));
        p.add(row, BorderLayout.SOUTH);
        return p;
    }
    // ---------- RIGHT SIDE: live bouquet picture + bill ----------
    JPanel buildRightSide() {
        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setBackground(BG);
        JPanel preview = makePanel("Your Bouquet");
        view = new BouquetView();
        preview.add(view, BorderLayout.CENTER);
        right.add(preview, BorderLayout.CENTER);
        
        JPanel bill = makePanel("Order Bill");
        bill.setPreferredSize(new Dimension(300, 250));
        billArea = new JTextArea();
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        billArea.setBackground(BG);
        billArea.setEditable(false);
        bill.add(new JScrollPane(billArea), BorderLayout.CENTER);
        
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        row.setBackground(Color.WHITE);
        row.add(makeButton("Checkout", PINK, e -> checkout()));
        row.add(makeButton("Clear", DARK, e -> reset()));
        bill.add(row, BorderLayout.SOUTH);
        right.add(bill, BorderLayout.SOUTH);
        return right;
    }
    // ---------- ACTIONS ----------
    void createBouquet() {
        bouquetCreated = true;
        JOptionPane.showMessageDialog(frame, "Your bouquet is ready. Now select your flowers in Step 2!",
                "Bouquet created", JOptionPane.INFORMATION_MESSAGE);
        updateBill();
    }
      void addFlower() {
        if (!bouquetCreated) {
            JOptionPane.showMessageDialog(frame, "Create your bouquet first.",
                                             "Step 1 first", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = table.getSelectedRow();
            if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please click a flower in the table.",
                                            "Select", JOptionPane.WARNING_MESSAGE);
            return;
        }
            int qty = (int) qtySpinner.getValue();
        int already = bouquet.getOrDefault(row, 0);
        Flower f = flowers.get(row);
        if (already + qty > f.getStock()) {
            JOptionPane.showMessageDialog(frame,
                    "Only " + f.getStock() + " " + f.getName() + "s available.",
                    "Out of stock", JOptionPane.ERROR_MESSAGE);
            return;
        }
            bouquet.put(row, already + qty);
        updateBill();
    }
     void removeFlower() {
        int row = table.getSelectedRow();
            if (row == -1 || !bouquet.containsKey(row)) return;
        int left = bouquet.get(row) - (int) qtySpinner.getValue();
        if (left > 0) bouquet.put(row, left);
        else bouquet.remove(row);
        updateBill();
    }
        void restock() {
        int row = table.getSelectedRow();
              if (row != -1) {
            flowers.get(row).addStock(10);
            refresh();
            table.setRowSelectionInterval(row, row);
        }
    }
    
    double[] totals() {
        double flowersCost = 0;
        for (int i : bouquet.keySet())
            flowersCost += flowers.get(i).getPrice() * bouquet.get(i);
           double wrapCost = wrapPrices[wrapBox.getSelectedIndex()];
        double cardCost = cardArea.getText().trim().isEmpty() ? 0 : cardPrice;
        return new double[]{flowersCost, wrapCost, cardCost};
    }
       void checkout() {
        if (bouquet.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Add some flowers first.",
                    "Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }
              double[] t = totals();
        for (int i : bouquet.keySet())
            flowers.get(i).reduceStock(bouquet.get(i));   // automatic inventory update 
                JOptionPane.showMessageDialog(frame,
                "Thank you! Total paid: " + bdt(t[0] + t[1] + t[2]),
                "Order complete", JOptionPane.INFORMATION_MESSAGE);
        reset();
    }
     void reset() {
        bouquet.clear();
        bouquetCreated = false;
        cardArea.setText("");
        refresh();
    }
    // ---------- REFRESH SCREEN ----------
    void refresh() {                       // redraws table + bill + picture
        if (model == null) return;
        model.setRowCount(0);
        for (Flower f : flowers) {
            model.addRow(new Object[]{f.getName(),
                    bdt(f.getPrice()), f.getStock()});
        }
        updateBill();
    }
     void updateBill() {                    // redraws bill + picture only
        if (billArea == null || view == null) return;
        double[] t = totals();
        StringBuilder sb = new StringBuilder();
        sb.append("   PETAL & CO. RECEIPT\n");
        sb.append("----------------------------\n");
          if (bouquetCreated) sb.append("Custom Bouquet\n");
        for (int i : bouquet.keySet()) {
            Flower f = flowers.get(i);
            int q = bouquet.get(i);
            sb.append(String.format("%-10s%3d x %4.0f = %6.0f\n",
                    f.getName(), q, f.getPrice(), f.getPrice() * q));
        }
         if (bouquetCreated) {
            sb.append(String.format("Wrap: %.0f BDT\n", t[1]));
            sb.append(String.format("Card: %.0f BDT\n", t[2]));
        }
          sb.append("----------------------------\n");
        sb.append("TOTAL: " + bdt(t[0] + t[1] + t[2]));
        billArea.setText(sb.toString());
        view.repaint();
    }
 // ---------- THE LIVE BOUQUET PICTURE ----------
    class BouquetView extends JPanel {
        BouquetView() { setBackground(BG); }

        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int cx = w / 2;
            int coneTop = (int) (h * 0.62);
            int tipY = h - 15;

// 1. list every flower the customer picked (mixed together)
            ArrayList<Flower> list = new ArrayList<>();
            boolean more = true;
            int round = 0;
            while (more) {
                more = false;
                for (int i : bouquet.keySet()) {
                    if (bouquet.get(i) > round) { list.add(flowers.get(i)); more = true; }
                }
                round++;
            }
            int n = list.size();

 // 2. work out rows and flower size so everything fits
            int rows = 0, cap = 0;
            while (cap < n) { cap += rows + 3; rows++; }
            double size = 46;
            if (rows > 0) {
                size = Math.min(46, (coneTop - 15) / (0.8 * (rows - 1) + 1));
                size = Math.min(size, (w - 20) / (0.9 * (rows + 2) + 1));
                size = Math.max(size, 10);
            }
            double rowGap = size * 0.8, spacing = size * 0.9;
            
            // 3. work out the position of each flower (narrow at bottom, wide at top)
            double[] xs = new double[n], ys = new double[n];
            int idx = 0;
            for (int r = 0; r < rows; r++) {
                int c = Math.min(r + 3, n - idx);
                double y = coneTop - 10 - size / 2 - r * rowGap;
                for (int j = 0; j < c; j++) {
                    xs[idx] = cx + (j - (c - 1) / 2.0) * spacing;
                    ys[idx] = y;
                    idx++;
                }
            }
            // 4. stems
            g.setStroke(new BasicStroke(2));
            g.setColor(GREEN);
            for (int k = 0; k < n; k++)
                g.drawLine((int) xs[k], (int) ys[k], cx, coneTop + 15);
             // 5. wrapping
            int wi = wrapBox.getSelectedIndex();
            g.setStroke(new BasicStroke(1));
            if (wi == 2) {                                   // luxury box
                int bw = (int) (w * 0.5), bx = cx - bw / 2, by = coneTop + 5, bh = h - by - 12;
                  g.setColor(wrapColors[2]);
                g.fillRoundRect(bx, by, bw, bh, 12, 12);
                g.setColor(new Color(0xD4AF37));
                g.fillRect(cx - 6, by, 12, bh);
                    } else {                                         // paper cone
                int half = (int) (w * 0.3);
                Polygon cone = new Polygon(new int[]{cx - half, cx + half, cx},
                        new int[]{coneTop, coneTop, tipY}, 3);
                  g.setColor(wrapColors[wi]);
                g.fillPolygon(cone);
                g.setColor(wi == 1 ? PINK : wrapColors[0].darker());
                g.drawPolygon(cone);
                     if (wi == 1) {                               // satin ribbon bow
                    int by = coneTop + (int) ((tipY - coneTop) * 0.4);
                    g.setColor(PINK);
                    g.fillOval(cx - 32, by - 9, 28, 18);
                    g.fillOval(cx + 4, by - 9, 28, 18);
                    g.setColor(PINK.darker());
                    g.fillOval(cx - 7, by - 7, 14, 14);
                }
            }
            // 6. flowers
            for (int k = 0; k < n; k++)
                list.get(k).draw(g, (int) xs[k], (int) ys[k], (int) size);
            // 7. personal card
            String msg = cardArea.getText().trim();
            if (!msg.isEmpty()) {
                if (msg.length() > 12) msg = msg.substring(0, 12) + "...";
                int cw = 100, ch = 34, cardX = w - cw - 8, cardY = h - ch - 8;
                 g.setColor(Color.WHITE);
                g.fillRoundRect(cardX, cardY, cw, ch, 8, 8);
                g.setColor(PINK);
                g.drawRoundRect(cardX, cardY, cw, ch, 8, 8);
                g.setFont(new Font("Serif", Font.ITALIC, 12));
                g.setColor(DARK);
                g.drawString(msg, cardX + 8, cardY + 21);
            }
               // 8. hint text
            if (n == 0) {
                g.setFont(TEXT);
                g.setColor(Color.GRAY);
                String hint = bouquetCreated ? "Now select your flowers!" : "Create your bouquet to begin";
                g.drawString(hint, cx - g.getFontMetrics().stringWidth(hint) / 2, coneTop / 2);
            }
        }
    }
     public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) { }
        SwingUtilities.invokeLater(() -> new FlowerShop());
    }
}
                


    

            
    
        
        


