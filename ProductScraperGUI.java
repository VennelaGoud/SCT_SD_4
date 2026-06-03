import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class ProductScraperGUI extends JFrame {

    private final JTextField urlField;
    private final JTable table;
    private final DefaultTableModel model;

    public ProductScraperGUI() {

        setTitle("E-Commerce Product Scraper");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());

        urlField = new JTextField();
        JButton scrapeButton = new JButton("Scrape");

        topPanel.add(new JLabel(" Website URL: "), BorderLayout.WEST);
        topPanel.add(urlField, BorderLayout.CENTER);
        topPanel.add(scrapeButton, BorderLayout.EAST);

        model = new DefaultTableModel(
                new String[]{"Product Name", "Price", "Rating"}, 0);

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton exportButton = new JButton("Export CSV");

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(exportButton, BorderLayout.SOUTH);

        scrapeButton.addActionListener(e -> scrapeProducts());

        exportButton.addActionListener(e -> exportCSV());
    }

    private void scrapeProducts() {

        String url = urlField.getText().trim();

        if (url.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a URL.");
            return;
        }

        model.setRowCount(0);

        try {

            Document doc = Jsoup.connect(url).get();
Elements products = doc.select("article.product_pod");

for (Element product : products) {
    String name = product.select("h3 a").attr("title");
    String price = product.select(".price_color").text();
    String rating = product.select("p.star-rating")
                           .attr("class")
                           .replace("star-rating", "")
                           .trim();

    model.addRow(new Object[]{name, price, rating});
}

            JOptionPane.showMessageDialog(
                    this,
                    "Products loaded successfully!");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCSV() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try (FileWriter writer = new FileWriter(file)) {

            writer.write("Product Name,Price,Rating\n");

            for (int i = 0; i < model.getRowCount(); i++) {

                writer.write(
                        model.getValueAt(i, 0) + "," +
                        model.getValueAt(i, 1) + "," +
                        model.getValueAt(i, 2) + "\n"
                );
            }

            JOptionPane.showMessageDialog(
                    this,
                    "CSV exported successfully!");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ProductScraperGUI().setVisible(true);
        });
    }
}