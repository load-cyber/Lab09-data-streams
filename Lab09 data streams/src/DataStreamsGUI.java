package datastreams;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreamsGUI extends JFrame {

    private JTextArea originalTextArea;
    private JTextArea filteredTextArea;
    private JTextField searchField;
    private JButton loadButton, searchButton, quitButton;

    private Path currentFilePath;

    public DataStreamsGUI() {
        setTitle("Java Data Streams");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top panel with search field and buttons
        JPanel topPanel = new JPanel(new FlowLayout());
        searchField = new JTextField(20);
        loadButton = new JButton("Load File");
        searchButton = new JButton("Search File");
        quitButton = new JButton("Quit");

        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(loadButton);
        topPanel.add(searchButton);
        topPanel.add(quitButton);
        add(topPanel, BorderLayout.NORTH);

        // Center panel with text areas
        originalTextArea = new JTextArea();
        filteredTextArea = new JTextArea();
        originalTextArea.setEditable(false);
        filteredTextArea.setEditable(false);

        JScrollPane originalScroll = new JScrollPane(originalTextArea);
        JScrollPane filteredScroll = new JScrollPane(filteredTextArea);

        JPanel textPanel = new JPanel(new GridLayout(1, 2));
        textPanel.add(originalScroll);
        textPanel.add(filteredScroll);
        add(textPanel, BorderLayout.CENTER);

        // Button Actions
        loadButton.addActionListener(this::loadFile);
        searchButton.addActionListener(this::searchFile);
        quitButton.addActionListener(e -> System.exit(0));
    }

    private void loadFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFilePath = fileChooser.getSelectedFile().toPath();
            originalTextArea.setText("");
            filteredTextArea.setText("");
            try (Stream<String> lines = Files.lines(currentFilePath)) {
                lines.forEach(line -> originalTextArea.append(line + "\n"));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to load file: " + ex.getMessage());
            }
        }
    }

    private void searchFile(ActionEvent e) {
        if (currentFilePath == null) {
            JOptionPane.showMessageDialog(this, "Please load a file first.");
            return;
        }

        String search = searchField.getText().trim();
        if (search.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a search term.");
            return;
        }

        filteredTextArea.setText("");
        try (Stream<String> lines = Files.lines(currentFilePath)) {
            List<String> results = lines
                    .filter(line -> line.contains(search))
                    .collect(Collectors.toList());

            results.forEach(line -> filteredTextArea.append(line + "\n"));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to read file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DataStreamsGUI().setVisible(true));
    }
}
