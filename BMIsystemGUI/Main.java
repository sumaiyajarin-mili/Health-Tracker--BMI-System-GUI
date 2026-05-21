import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

// Gauge Design
class BMIGauge extends JComponent {
    private double bmi = 0;
    public void setBMI(double bmi) { this.bmi = bmi; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int size = 280; 
        int x = (w - size) / 2, y = 30;

        //Gauge Ark Drawing 
        g2.setStroke(new BasicStroke(35, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(220, 53, 69)); g2.drawArc(x, y, size, size, 150, 30); // Underweight
        g2.setColor(new Color(40, 167, 69));  g2.drawArc(x, y, size, size, 90, 60);  // Normal
        g2.setColor(new Color(255, 193, 7));  g2.drawArc(x, y, size, size, 45, 45);  // Overweight
        g2.setColor(new Color(150, 40, 40)); g2.drawArc(x, y, size, size, 0, 45);   // Obese

        //Needle Logic
        double angle = 180 - (Math.min(Math.max(bmi, 10), 40) - 10) * (180.0 / 30.0);
        double rad = Math.toRadians(angle);
        int cx = x + size / 2, cy = y + size / 2;
        int nx = cx + (int) (Math.cos(rad) * (size / 2 - 10)), ny = cy - (int) (Math.sin(rad) * (size / 2 - 10));

        g2.setColor(new Color(41, 73, 101)); // Navy Color
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx, cy, nx, ny);
        g2.fillOval(cx - 8, cy - 8, 16, 16);
    }
}
public class Main extends JFrame {
    private UserManager userManager = new UserManager();
    private HealthService healthService = new HealthService();
    private CardLayout cardLayout = new CardLayout();
    private JPanel container = new JPanel(cardLayout);
    private BMIGauge gauge = new BMIGauge();
    
    //Medical Report Labels
    private JLabel bmiLbl = new JLabel("BMI: --");
    private JLabel catLbl = new JLabel("Category: --");
    private JLabel idealLbl = new JLabel("Ideal Weight: --");
    private JLabel adviceLbl = new JLabel("Advice: Waiting for input...");

    private final Color NAVY = new Color(41, 73, 101);
    private final Color HEALTH_GREEN = new Color(40, 167, 69);

    public Main() {
        setTitle("HealthTracker Pro");
        setSize(750, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        container.add(createLoginScreen(), "Login");
        container.add(createDashboard(), "Dash");
        add(container);
        setVisible(true);
    }
    private JPanel createLoginScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE); //White Background
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.anchor = GridBagConstraints.WEST;

        JTextField uF = new JTextField(15);
        JPasswordField pF = new JPasswordField(15);
        
        JButton lB = new JButton("LOGIN");
        lB.setBackground(NAVY); lB.setForeground(Color.WHITE);
        lB.setPreferredSize(new Dimension(100, 35));

        JButton rB = new JButton("REGISTER");
        rB.setBackground(HEALTH_GREEN); rB.setForeground(Color.WHITE);
        rB.setPreferredSize(new Dimension(100, 35));

        g.gridx = 0; g.gridy = 0; p.add(new JLabel("Username:"), g);
        g.gridx = 1; p.add(uF, g);
        g.gridx = 0; g.gridy = 1; p.add(new JLabel("Password:"), g);
        g.gridx = 1; p.add(pF, g);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(lB); btnPanel.add(rB);
        
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; 
        g.anchor = GridBagConstraints.CENTER;
        p.add(btnPanel, g);

        // Actions
        rB.addActionListener(e -> {
            if(userManager.register(uF.getText(), new String(pF.getPassword())))
                JOptionPane.showMessageDialog(this, "Registration Successful!");
            else JOptionPane.showMessageDialog(this, "Try another username.");
        });

        lB.addActionListener(e -> {
            if(userManager.login(uF.getText(), new String(pF.getPassword()))) cardLayout.show(container, "Dash");
            else JOptionPane.showMessageDialog(this, "Invalid Login!");
        });
        return p;
    }

    private JPanel createDashboard() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);
        //Input Panel
        JPanel leftInput = new JPanel(new GridLayout(8, 1, 5, 5));
        leftInput.setPreferredSize(new Dimension(200, 0));
        leftInput.setBorder(new CompoundBorder(new MatteBorder(0,0,0,1, Color.LIGHT_GRAY), new EmptyBorder(20,15,20,15)));
        
        JTextField wT = new JTextField(); JTextField hT = new JTextField(); JTextField aT = new JTextField();
        JButton calcBtn = new JButton("Calculate BMI");
        calcBtn.setBackground(HEALTH_GREEN); calcBtn.setForeground(Color.WHITE);

        leftInput.add(new JLabel("Weight (kg):")); leftInput.add(wT);
        leftInput.add(new JLabel("Height (m):")); leftInput.add(hT);
        leftInput.add(new JLabel("Age:")); leftInput.add(aT);
        leftInput.add(new JLabel("")); leftInput.add(calcBtn);

// Gauge and medical report boxxxx 
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.WHITE);
        center.add(gauge, BorderLayout.CENTER);

        JPanel resultBox = new JPanel(new GridLayout(4, 1, 5, 5));
        resultBox.setBorder(new CompoundBorder(new EmptyBorder(10, 50, 30, 50), 
                           new TitledBorder(new LineBorder(NAVY, 2), "MEDICAL REPORT")));
        resultBox.setBackground(new Color(245, 248, 250));
        
        Font resFont = new Font("SansSerif", Font.BOLD, 14);
        bmiLbl.setFont(resFont); catLbl.setFont(resFont); idealLbl.setFont(resFont); adviceLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        
        resultBox.add(bmiLbl); resultBox.add(catLbl); resultBox.add(idealLbl); resultBox.add(adviceLbl);
        center.add(resultBox, BorderLayout.SOUTH);

        //Action Button
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottom.setBackground(NAVY);
        String[] bts = {"Check Category", "View History", "Daily Tip"};
        for(String s : bts) {
            JButton b = new JButton(s);
            b.setBackground(Color.WHITE); b.setForeground(NAVY);
            bottom.add(b);
            if(s.equals("Daily Tip")) b.addActionListener(e -> JOptionPane.showMessageDialog(this, healthService.getDailyTip()));
            if(s.equals("View History")) b.addActionListener(e -> showHistory());
            if(s.equals("Check Category")) b.addActionListener(e -> {
                String msg = catLbl.getText().equals("Category: --") ? "Please calculate first!" : catLbl.getText();
                JOptionPane.showMessageDialog(this, msg);
            });
        }

        calcBtn.addActionListener(e -> {
            try {
                HealthRecord hr = new HealthRecord(Double.parseDouble(wT.getText()), 
                                                  Double.parseDouble(hT.getText()), 
                                                  Integer.parseInt(aT.getText()));
                healthService.addRecord(hr);
                gauge.setBMI(hr.bmi);
                bmiLbl.setText("BMI: " + String.format("%.2f", hr.bmi));
                catLbl.setText("Category: " + hr.category);
                idealLbl.setText("Ideal Weight: " + String.format("%.2f", BMICalculator.idealWeight(hr.height)) + " kg");
                adviceLbl.setText("Advice: " + hr.advice);
            } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Please enter valid numbers!"); }
        });

        main.add(leftInput, BorderLayout.WEST);
        main.add(center, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);
        return main;
    }
    private void showHistory() {
        List<HealthRecord> records = healthService.getHistory();
        StringBuilder sb = new StringBuilder("=== MEDICAL HISTORY (Total: " + records.size() + ") ===\n\n");
        for(HealthRecord r : records) {
            sb.append("BMI: ").append(String.format("%.1f", r.bmi))
              .append(" | ").append(r.category)
              .append(" | Ideal: ").append(String.format("%.1f", BMICalculator.idealWeight(r.height)))
              .append("\nAdvice: ").append(r.advice)
              .append("\n------------------------------------\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 40)), "History", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new Main()); }
}