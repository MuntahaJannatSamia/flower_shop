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


class Flower{
    private String name;          
    private double price;
    private int stock;

      private Color petalColor;  
    private Color centerColor;
    private int petals;

    private Image image;
    private ImageIcon flowerIcon;

     public Flower(String name, double price, int stock,
                  Color petalColor, Color centerColor,
                  int petals, String imagePath) {
           this.name = name;
        this.price = price;
        this.stock = stock;
        this.petalColor = petalColor;
        this.centerColor = centerColor;
        this.petals = petals;

            java.net.URL url = Flower.class.getResource(imagePath);
         
        if (url != null) {
            flowerIcon = new ImageIcon(url);
            image = flowerIcon.getImage();
        } else {
            System.out.println("Image not found: " + imagePath);
        }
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
