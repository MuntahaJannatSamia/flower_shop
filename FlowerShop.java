import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;


public class FlowerShop {
    private String name;          
    private double price;
    private int stock;
    
    public static void main(String[] args) {

        JFrame frame = new JFrame("FLORÈA - Flower Shop");
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(255, 218, 225));
        panel.setLayout(new GridLayout(5, 1, 5, 5));

        JLabel title = new JLabel("FLORÈA", JLabel.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 45));
        title.setForeground(new Color(46, 100, 65));

        JLabel tagline = new JLabel("Made to bloom", JLabel.CENTER);
        tagline.setFont(new Font("Serif", Font.ITALIC, 20));
        tagline.setForeground(new Color(46, 100, 65));

        JLabel welcome = new JLabel(
            "Welcome to our Flower Shop!", JLabel.CENTER
        );
        welcome.setFont(new Font("Serif", Font.PLAIN, 22));
        welcome.setForeground(new Color(46, 100, 65));

        JButton button = new JButton("Explore Flowers");
        button.setFont(new Font("Serif", Font.BOLD, 16));
        button.setForeground(new Color(46, 100, 65));
        button.setBackground(new Color(255, 240, 243));

        button.addActionListener(e ->
            JOptionPane.showMessageDialog(frame, "Welcome to FLORÈA!")
        );

        panel.add(title);
        panel.add(tagline);
        panel.add(new JLabel(""));
        panel.add(welcome);
        panel.add(button);

        frame.add(panel);
        frame.setVisible(true);
    }
    public static void showFlowers(JFrame frame) {
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 15));
        JFrame flowerFrame = new JFrame("FLORÈA - Our Flowers");
        flowerFrame.setSize(750, 500);
        flowerFrame.setLocationRelativeTo(frame);
        flowerFrame.add(panel);
        flowerFrame.setVisible(true);
}}
