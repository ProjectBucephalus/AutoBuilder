package main;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import main.compile.AutoBuilder;

public class BuilderFrame extends JFrame implements ActionListener {
    private static final int metersToPixels = 100;

    private final JLabel imageLabel;
    private final JTextField autoString = new JTextField(30);
    private final JTextField startX = new JTextField("0", 4);
    private final JTextField startY = new JTextField("0", 4);
    private final JTextArea autoErrors = new JTextArea("foo\nbar");

    private final ArrayList<Point2D.Double> pathPoints = new ArrayList<>();

    public BuilderFrame() {
        int imageWidth = (int) (Main.fieldWidth * metersToPixels);
        int imageHeight = (int) (Main.fieldLength * metersToPixels);

        setTitle("Auto Builder");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(imageWidth, (imageHeight / 2) + 300);
        // setResizable(false);
        setLayout(new FlowLayout());
        setVisible(true);

        BufferedImage fieldImage = null;
        try {
            fieldImage = ImageIO.read(getClass().getResource("field.png"));
        } catch (IOException e) {
            throw new RuntimeException();
            // TODO: handle exception
        }

        imageLabel = new JLabel(
                new ImageIcon(fieldImage.getScaledInstance(imageWidth, imageHeight, Image.SCALE_DEFAULT)));
        imageLabel.setBounds(0, -imageHeight / 2, imageWidth, imageHeight);
        add(imageLabel);

        autoString.setFont(autoString.getFont().deriveFont(30f));
        autoString.setSize(945, autoString.getHeight());
        // autoString.setLocation(0, getHeight() - (autoString.getHeight() * 3) - 30);

        autoErrors.setFont(autoErrors.getFont().deriveFont(30f));
        autoErrors.setSize(945, autoErrors.getHeight());
        autoErrors.setLocation(0, 900);

        var inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.X_AXIS));
        inputPanel.add(autoString);
        inputPanel.add(startX);
        inputPanel.add(startY);
        add(inputPanel);

        add(autoErrors);

        repaint();
        // paint(getGraphics());
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        for (int x = 0; x < pathPoints.size() - 1; x++) {
            var point1 = pathPoints.get(x);
            var point2 = pathPoints.get(x + 1);
            g.drawLine(fieldToPixel(point1.x), fieldToPixel(point1.y), fieldToPixel(point2.x), fieldToPixel(point2.y));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        var source = e.getSource();
        if (source == autoString || source == startX || source == startY) {
            pathPoints.clear();
            autoErrors.setText("");
            var start = new Point2D.Double(valueOf(startX), valueOf(startY));
            AutoBuilder.compile(autoErrors::append, pathPoints::add, start, autoString.getText());
        }

        repaint();
    }

    private double valueOf(JTextField field) {
        try {
            return Double.valueOf(field.getText());
        } catch (NumberFormatException _) {
            return 0;
        }
    }

    private int fieldToPixel(double coord) {
        return (int) (coord * metersToPixels);
    }
}
