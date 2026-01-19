import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Main extends JFrame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
        System.out.println("UI created");
    }
    private final Stage stage = new Stage();
    private Main() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Assignment 2 - Weather Grid Game");
        Canvas canvas = new Canvas();
        setContentPane(canvas);
        pack();                     
        setResizable(false);
        setLocationRelativeTo(null); 
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stage.shutdown();
            }
        });
    }
    private class Canvas extends JPanel {
        private final Timer repaintTimer;
        Canvas() {
            setPreferredSize(new Dimension(1024, 720));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    stage.handleMouseClick(e.getPoint());
                    repaint();               
                }
            });
            repaintTimer = new Timer(16, e -> repaint());
            repaintTimer.start();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            stage.paint(g, getMousePosition());
        }
    }
}