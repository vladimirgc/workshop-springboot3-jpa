package com.educandoweb.course.services;

import java.awt.image.BufferedImage;

import org.springframework.stereotype.Service;

@Service
public class ImageEnhancementService {

    private static final double MAX_BRIGHTNESS_ADJUSTMENT = 25.0;

    private static final double CONTRAST_FACTOR = 1.08;

    /**
     * Melhora automaticamente a iluminacao do produto.
     *
     * Preserva o canal Alpha e evita alterar pixels
     * completamente transparentes.
     */
    public BufferedImage enhanceImage(
            BufferedImage originalImage
    ) {

        if (originalImage == null) {
            throw new IllegalArgumentException(
                    "A imagem nao foi informada."
            );
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        BufferedImage enhancedImage = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_ARGB
        );

        double averageBrightness =
                calculateAverageBrightness(originalImage);

        double brightnessAdjustment =
                calculateBrightnessAdjustment(
                        averageBrightness
                );

        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                int pixel = originalImage.getRGB(x, y);

                int alpha = (pixel >>> 24) & 0xFF;

                if (alpha == 0) {
                    enhancedImage.setRGB(x, y, pixel);
                    continue;
                }

                int red = (pixel >>> 16) & 0xFF;
                int green = (pixel >>> 8) & 0xFF;
                int blue = pixel & 0xFF;

                red = adjustChannel(
                        red,
                        brightnessAdjustment
                );

                green = adjustChannel(
                        green,
                        brightnessAdjustment
                );

                blue = adjustChannel(
                        blue,
                        brightnessAdjustment
                );

                int enhancedPixel =
                        (alpha << 24)
                        | (red << 16)
                        | (green << 8)
                        | blue;

                enhancedImage.setRGB(
                        x,
                        y,
                        enhancedPixel
                );
            }
        }

        return enhancedImage;
    }

    /**
     * Calcula o brilho medio dos pixels visiveis.
     */
    private double calculateAverageBrightness(
            BufferedImage image
    ) {

        double totalBrightness = 0.0;
        double totalWeight = 0.0;

        for (int y = 0; y < image.getHeight(); y++) {

            for (int x = 0; x < image.getWidth(); x++) {

                int pixel = image.getRGB(x, y);

                int alpha = (pixel >>> 24) & 0xFF;

                if (alpha < 128) {
                    continue;
                }

                int red = (pixel >>> 16) & 0xFF;
                int green = (pixel >>> 8) & 0xFF;
                int blue = pixel & 0xFF;

                double brightness =
                        (0.2126 * red)
                        + (0.7152 * green)
                        + (0.0722 * blue);

                double weight = alpha / 255.0;

                totalBrightness += brightness * weight;
                totalWeight += weight;
            }
        }

        if (totalWeight == 0.0) {
            return 128.0;
        }

        return totalBrightness / totalWeight;
    }

    /**
     * Define um ajuste moderado de brilho.
     */
    private double calculateBrightnessAdjustment(
            double averageBrightness
    ) {

        double targetBrightness = 135.0;

        double adjustment =
                (targetBrightness - averageBrightness) * 0.35;

        return Math.max(
                -MAX_BRIGHTNESS_ADJUSTMENT,
                Math.min(
                        MAX_BRIGHTNESS_ADJUSTMENT,
                        adjustment
                )
        );
    }

    /**
     * Ajusta brilho e contraste de um canal RGB.
     */
    private int adjustChannel(
            int channel,
            double brightnessAdjustment
    ) {

        double value =
                ((channel - 128.0) * CONTRAST_FACTOR)
                + 128.0
                + brightnessAdjustment;

        return (int) Math.max(
                0,
                Math.min(
                        255,
                        Math.round(value)
                )
        );
    }
}