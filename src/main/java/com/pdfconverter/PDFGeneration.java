package com.pdfconverter;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class PDFGeneration {
    public static void generatePdf(
            List<File> files,
            File output,
            Mode mode,
            Consumer<String> progress
    ) throws Exception {

        if (files.isEmpty())
            throw new Exception("No supported images found.");

        try (PDDocument doc = new PDDocument()) {
            int i = 0;

            for (File f : files) {
                i++;
                progress.accept("Processing " + i + " / " + files.size() + ": " + f.getName());

                String name = f.getName().toLowerCase(Locale.ROOT);
                PDImageXObject img;

                // Original JPEG - no recompression
                if (mode == Mode.ORIGINAL && (name.endsWith(".jpg") || name.endsWith(".jpeg"))) {

                    img = PDImageXObject.createFromFileByContent(f, doc);

                } else {
                    BufferedImage original = ImageIO.read(f);

                    if (original == null)
                        throw new Exception("Failed to read: " + f.getName());

                    BufferedImage bi = original;
                    try {
                        // Resize image if necessary
                        if (mode != Mode.ORIGINAL) {
                            float dpi = mode == Mode.STANDARD ? STANDARD_DPI : MAXIMUM_DPI;
                            bi = resizeForPdf(original, dpi);
                        }

                        // JPEG compression

                        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
                            float quality = mode == Mode.MAXIMUM ? MAXIMUM_JPEG_QUALITY : STANDARD_JPEG_QUALITY;
                            img = createJpegImage(doc, bi, quality);

                        } else {
                            // PNG, BMP, GIF - lossless
                            img = LosslessFactory.createFromImage(doc, bi);
                        }

                    } finally {
                        if (bi != original)
                            bi.flush();

                        original.flush();
                    }
                }
                // A4 page orientation
                PDRectangle pageSize = img.getWidth() > img.getHeight() ?
                                new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()) :
                                PDRectangle.A4;

                PDPage page = new PDPage(pageSize);
                doc.addPage(page);

                // Fit image to page
                float scale = Math.min(
                        (pageSize.getWidth() - 2 * MARGIN) / img.getWidth(),
                        (pageSize.getHeight() - 2 * MARGIN) / img.getHeight()
                );

                float w = img.getWidth() * scale;
                float h = img.getHeight() * scale;

                float x = (pageSize.getWidth() - w) / 2;
                float y = (pageSize.getHeight() - h) / 2;

                try (PDPageContentStream stream = new PDPageContentStream(doc, page)) {
                    stream.drawImage(img, x, y, w, h);
                }
            }

            progress.accept("Saving PDF...");
            doc.save(output);
        }
    }

    // =====================================================
    // IMAGE RESIZING
    // =====================================================

    private static BufferedImage resizeForPdf(BufferedImage source, float dpi) {
        float maxWidth = (PDRectangle.A4.getWidth() - 2 * MARGIN) / 72f * dpi;
        float maxHeight = (PDRectangle.A4.getHeight() - 2 * MARGIN) / 72f * dpi;

        if (source.getWidth() > source.getHeight()) {
            maxWidth = (PDRectangle.A4.getHeight() - 2 * MARGIN) / 72f * dpi;
            maxHeight = (PDRectangle.A4.getWidth() - 2 * MARGIN) / 72f * dpi;
        }

        double scale = Math.min(1.0, Math.min(maxWidth / source.getWidth(), maxHeight / source.getHeight()));

        if (scale >= 1.0)
            return source;

        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        int imageType = source.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage resized = new BufferedImage(width, height, imageType);
        Graphics2D g = resized.createGraphics();

        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(source, 0, 0, width, height, null);
        } finally {
            g.dispose();
        }

        return resized;
    }

    // =====================================================
    // JPEG COMPRESSION
    // =====================================================

    private static PDImageXObject createJpegImage(PDDocument doc, BufferedImage source, float quality
    ) throws Exception {
        BufferedImage rgb = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();

        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
            g.drawImage(source, 0, 0, null);
        } finally {
            g.dispose();
        }
        try {
            return JPEGFactory.createFromImage(doc, rgb, quality);
        } finally {
            rgb.flush();
        }
    }

    private static final float STANDARD_DPI = 200f;
    private static final float MAXIMUM_DPI = 120f;

    private static final float STANDARD_JPEG_QUALITY = 0.85f;
    private static final float MAXIMUM_JPEG_QUALITY = 0.70f;

    private static final float MARGIN = 24f;
}
