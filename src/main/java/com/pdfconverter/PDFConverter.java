package com.pdfconverter;

import org.apache.pdfbox.pdmodel.*;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

public class PDFConverter extends JFrame {

    private static File folder;

    private final JTextField path =
            new JTextField("No folder selected");

    private final JLabel status =
            new JLabel("Select folder");

    private final JButton create =
            new JButton("Create PDF");

    private final JComboBox<String> qualityMode =
            new JComboBox<>(new String[]{
                    "Original",
                    "Standard",
                    "Maximum"
            });

    // =====================================================
    // GUI
    // =====================================================

    public PDFConverter() {
        super("PDF Converter");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(650, 270);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        GridBagConstraints c = new GridBagConstraints();

        c.insets = new Insets(7, 7, 7, 7);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Pack images into single PDF");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;

        panel.add(title, c);

        path.setEditable(false);

        c.gridy = 1;
        c.gridwidth = 1;
        c.weightx = 1;

        panel.add(path, c);

        JButton browse = new JButton("Select folder…");

        c.gridx = 1;
        c.weightx = 0;

        panel.add(browse, c);

        JLabel qualityLabel = new JLabel("PDF quality:");

        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 0;

        panel.add(qualityLabel, c);

        c.gridx = 1;
        c.weightx = 1;

        panel.add(qualityMode, c);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;

        panel.add(status, c);

        create.setEnabled(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(create);
        c.gridy = 4;
        panel.add(buttons, c);
        setContentPane(panel);
        browse.addActionListener(e -> chooseFolder());
        create.addActionListener(e -> makePdf());
    }

    private Mode getSelectedMode() {

        switch (qualityMode.getSelectedIndex()) {
            case 1:
                return Mode.STANDARD;
            case 2:
                return Mode.MAXIMUM;
            default:
                return Mode.ORIGINAL;
        }
    }

    // =====================================================
    // IMAGE FILES
    // =====================================================

    private static List<File> images(File directory) {

        if (directory == null || !directory.isDirectory())
            return List.of();

        File[] files = directory.listFiles(f -> {
            String n = f.getName().toLowerCase(Locale.ROOT);
            return f.isFile() &&
                    (n.endsWith(".jpg") ||
                            n.endsWith(".jpeg") ||
                            n.endsWith(".png") ||
                            n.endsWith(".bmp") ||
                            n.endsWith(".gif"));
        });

        if (files == null)
            return List.of();

        Arrays.sort(files, (f1, f2) ->
                HelperMethods.naturalCompare(
                        f1.getName(),
                        f2.getName()
                )
        );

        return Arrays.asList(files);
    }

    // =====================================================
    // GUI - SELECT FOLDER
    // =====================================================

    private void chooseFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select folder");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            folder = chooser.getSelectedFile();
            path.setText(folder.getAbsolutePath());
            int count = images(folder).size();
            status.setText("Images found: " + count);
            create.setEnabled(count > 0);
        }
    }

    // =====================================================
    // GUI - CREATE PDF
    // =====================================================

    private void makePdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save PDF");
        chooser.setSelectedFile(new File(folder, "output.pdf"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File out = chooser.getSelectedFile();

        if (!out.getName().toLowerCase(Locale.ROOT).endsWith(".pdf"))
            out = new File(out.getParentFile(),out.getName() + ".pdf");

        final File output = out;
        final List<File> files = images(folder);
        final Mode mode = getSelectedMode();
        create.setEnabled(false);
        status.setText("Converting PDF...");

        new SwingWorker<Void, String>() {
            protected Void doInBackground() throws Exception {
               PDFGeneration.generatePdf( files,output, mode, message -> publish(message));
               return null;
            }

            protected void process(List<String> messages) {
                if (!messages.isEmpty()) {
                    status.setText(
                            messages.get(messages.size() - 1)
                    );
                }
            }

            protected void done() {
                create.setEnabled(true);
                try {
                    get();
                    status.setText("Done: " + output.getName());

                    JOptionPane.showMessageDialog(
                            PDFConverter.this,
                            "PDF created:\n" +
                                    output.getAbsolutePath()
                    );

                } catch (Exception ex) {
                    Throwable t = ex;

                    while (t.getCause() != null)
                        t = t.getCause();

                    status.setText("Error occurred.");
                    JOptionPane.showMessageDialog(
                            PDFConverter.this,
                            t.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    // =====================================================
    // CLI - COMMAND LINE MODE
    // =====================================================

    private static void runCommandLine(String[] args) {

        if (args.length < 2 || args.length > 3) {
            printUsage();
            System.exit(1);
            return;
        }

        File inputFolder = new File(args[0]);

        if (!inputFolder.exists() || !inputFolder.isDirectory()) {
            System.err.println("ERROR: Invalid input folder: " + inputFolder.getAbsolutePath());
            System.exit(1);
            return;
        }

        Mode mode;

        switch (args[1].toLowerCase(Locale.ROOT)) {

            case "original":
                mode = Mode.ORIGINAL;
                break;

            case "standard":
                mode = Mode.STANDARD;
                break;

            case "maximum":
                mode = Mode.MAXIMUM;
                break;

            default:
                System.err.println("ERROR: Unknown quality mode: " + args[1]);
                printUsage();
                System.exit(1);
                return;
        }

        List<File> files = images(inputFolder);

        if (files.isEmpty()) {
            System.err.println("ERROR: No supported images found in folder.");
            System.exit(1);
            return;
        }

        File output;

        if (args.length == 3) {
            File specifiedOutput = new File(args[2]);

            if (specifiedOutput.isAbsolute())
                output = specifiedOutput;
             else
                output = new File(inputFolder, args[2]);
        } else
            output = new File(inputFolder, "output.pdf");


        if (!output.getName().toLowerCase(Locale.ROOT).endsWith(".pdf"))
            output = new File(output.getParentFile(), output.getName() + ".pdf");

        try {
            System.out.println("PDF Converter");
            System.out.println("------------------------------");
            System.out.println("Input folder: " + inputFolder.getAbsolutePath());
            System.out.println("Images found: " + files.size());
            System.out.println("Quality mode: " + mode);
            System.out.println("Output file: " + output.getAbsolutePath());
            System.out.println("------------------------------");

            final File finalOutput = output;
            PDFGeneration.generatePdf(files, finalOutput, mode, System.out::println);

            System.out.println("------------------------------");
            System.out.println("SUCCESS: PDF created successfully.");
            System.out.println("Output: " + finalOutput.getAbsolutePath());

        } catch (Exception ex) {
            System.err.println("------------------------------");
            System.err.println("ERROR: " + ex.getMessage());

            ex.printStackTrace();
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println();

        System.out.println("PDF Converter - Usage:");
        System.out.println();

        System.out.println("java -jar PDFConverter.jar <folder> <quality> [output]");
        System.out.println();

        System.out.println("Quality modes:");
        System.out.println("  original  - Original quality");
        System.out.println("  standard  - 200 DPI, JPEG 85%");
        System.out.println("  maximum   - 120 DPI, JPEG 70%");
        System.out.println();

        System.out.println("Examples:");
        System.out.println("java -jar PDFConverter.jar \"<path_to_images>>\" original");
        System.out.println("java -jar PDFConverter.jar \"<path_to_images>>\" standard");
        System.out.println("java -jar PDFConverter.jar \"<path_to_images>>\" maximum");
        System.out.println("java -jar PDFConverter.jar \"<path_to_images>>\" maximum compressed.pdf");
        System.out.println();
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {
        if (args.length == 0)
            SwingUtilities.invokeLater(
                    () -> new PDFConverter().setVisible(true)
            );

         else
            runCommandLine(args);
    }
}