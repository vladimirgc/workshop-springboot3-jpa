package com.educandoweb.course.services;

import com.educandoweb.course.entities.enums.ImageMode;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageProcessingService {

    private static final int IMAGE_SIZE = 1600;

    private static final double MARKETPLACE_OCCUPANCY = 0.85;
    private static final double CATALOG_OCCUPANCY = 0.75;
    private static final double TRANSPARENT_OCCUPANCY = 0.90;

    private static final int ALPHA_THRESHOLD = 10;

    /**
     * Processa a imagem com resolucao e ocupacao personalizadas.
     *
     * @param productImage imagem do produto com fundo removido
     * @param imageMode modo MARKETPLACE, CATALOG ou TRANSPARENT
     * @param imageSize resolucao da imagem final
     * @param occupancy ocupacao do produto entre 0.60 e 0.95
     * @return imagem processada em bytes
     */
    public byte[] processImage(
            BufferedImage productImage,
            ImageMode imageMode,
            int imageSize,
            double occupancy
    ) throws IOException {

        // Valida a imagem e o modo de processamento.
        validateImage(productImage, imageMode);

        // Valida a resolucao solicitada.
        if (imageSize != 1000
                && imageSize != 1200
                && imageSize != 1600
                && imageSize != 2000) {

            throw new IllegalArgumentException(
                    "Resolucao de imagem nao permitida."
            );
        }

        // Valida a ocupacao do produto.
        if (!Double.isFinite(occupancy)
                || occupancy < 0.60
                || occupancy > 0.95) {

            throw new IllegalArgumentException(
                    "A ocupacao deve estar entre 60% e 95%."
            );
        }

        // Verifica se o fundo deve ser transparente.
        boolean transparentBackground =
                imageMode == ImageMode.TRANSPARENTE;

        // Define o tipo da imagem de saida.
        int imageType = transparentBackground
                ? BufferedImage.TYPE_INT_ARGB
                : BufferedImage.TYPE_INT_RGB;

        // Cria a imagem final.
        BufferedImage outputImage = new BufferedImage(
                imageSize,
                imageSize,
                imageType
        );

        Graphics2D graphics = outputImage.createGraphics();

        try {

            // Configura a qualidade da renderizacao.
            configureRenderingQuality(graphics);

            // Aplica o fundo conforme o modo selecionado.
            if (!transparentBackground) {

                Color backgroundColor =
                        getBackgroundColor(imageMode);

                graphics.setColor(backgroundColor);

                graphics.fillRect(
                        0,
                        0,
                        imageSize,
                        imageSize
                );
            }

            // Calcula a area disponivel para o produto.
            int availableSize = (int) Math.round(
                    imageSize * occupancy
            );

            // Identifica os limites visiveis do produto.
            Rectangle productBounds =
                    calculateProductBounds(productImage);

            // Calcula a escala preservando a proporcao.
            double scale = Math.min(
                    (double) availableSize / productBounds.width,
                    (double) availableSize / productBounds.height
            );

            // Calcula as dimensoes finais do produto.
            int targetWidth = Math.max(
                    1,
                    (int) Math.round(
                            productBounds.width * scale
                    )
            );

            int targetHeight = Math.max(
                    1,
                    (int) Math.round(
                            productBounds.height * scale
                    )
            );

            // Centraliza o produto horizontalmente.
            int positionX =
                    (imageSize - targetWidth) / 2;

            // Centraliza o produto verticalmente.
            int positionY =
                    (imageSize - targetHeight) / 2;

            // Desenha somente a regiao visivel do produto.
            graphics.drawImage(
                    productImage,

                    positionX,
                    positionY,
                    positionX + targetWidth,
                    positionY + targetHeight,

                    productBounds.x,
                    productBounds.y,
                    productBounds.x + productBounds.width,
                    productBounds.y + productBounds.height,

                    null
            );

        } finally {

            graphics.dispose();
        }

        // Define o formato de saida.
        String outputFormat = transparentBackground
                ? "png"
                : "jpg";

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        // Grava a imagem no formato escolhido.
        boolean imageWritten = ImageIO.write(
                outputImage,
                outputFormat,
                outputStream
        );

        if (!imageWritten) {

            throw new IOException(
                    "Nao foi possivel gerar a imagem processada."
            );
        }

        return outputStream.toByteArray();
    }
    
    public byte[] processImage(
            BufferedImage productImage,
            ImageMode imageMode
    ) throws IOException {

        validateImage(productImage, imageMode);

        boolean transparentBackground =
                imageMode == ImageMode.TRANSPARENTE;

        int imageType = transparentBackground
                ? BufferedImage.TYPE_INT_ARGB
                : BufferedImage.TYPE_INT_RGB;

        BufferedImage outputImage = new BufferedImage(
                IMAGE_SIZE,
                IMAGE_SIZE,
                imageType
        );

        Graphics2D graphics = outputImage.createGraphics();

        try {

            configureRenderingQuality(graphics);

            // Aplica a cor de fundo conforme o modo.
            if (!transparentBackground) {

                Color backgroundColor =
                        getBackgroundColor(imageMode);

                graphics.setColor(backgroundColor);

                graphics.fillRect(
                        0,
                        0,
                        IMAGE_SIZE,
                        IMAGE_SIZE
                );
            }

            // Define a ocupação do produto na imagem final.
            double occupancy =
                    getProductOccupancy(imageMode);

            int availableSize =
                    (int) Math.round(IMAGE_SIZE * occupancy);

            // Identifica os limites visíveis do produto.
            Rectangle productBounds =
                    calculateProductBounds(productImage);

            // Calcula a escala preservando a proporção.
            double scale = Math.min(
                    (double) availableSize / productBounds.width,
                    (double) availableSize / productBounds.height
            );

            int targetWidth = Math.max(
                    1,
                    (int) Math.round(
                            productBounds.width * scale
                    )
            );

            int targetHeight = Math.max(
                    1,
                    (int) Math.round(
                            productBounds.height * scale
                    )
            );

            // Centraliza o produto na imagem final.
            int positionX =
                    (IMAGE_SIZE - targetWidth) / 2;

            int positionY =
                    (IMAGE_SIZE - targetHeight) / 2;

            // Desenha apenas a região que contém o produto.
            graphics.drawImage(
                    productImage,

                    positionX,
                    positionY,
                    positionX + targetWidth,
                    positionY + targetHeight,

                    productBounds.x,
                    productBounds.y,
                    productBounds.x + productBounds.width,
                    productBounds.y + productBounds.height,

                    null
            );

        } finally {

            graphics.dispose();
        }

        // Define o formato de saída.
        String outputFormat = transparentBackground
                ? "png"
                : "jpg";

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        boolean imageWritten = ImageIO.write(
                outputImage,
                outputFormat,
                outputStream
        );

        if (!imageWritten) {

            throw new IOException(
                    "Não foi possível gerar a imagem processada."
            );
        }

        return outputStream.toByteArray();
    }

    /**
     * Valida a imagem e o modo de processamento.
     */
    private void validateImage(
            BufferedImage productImage,
            ImageMode imageMode
    ) {

        if (productImage == null) {

            throw new IllegalArgumentException(
                    "A imagem do produto não foi informada."
            );
        }

        if (productImage.getWidth() <= 0
                || productImage.getHeight() <= 0) {

            throw new IllegalArgumentException(
                    "A imagem possui dimensões inválidas."
            );
        }

        if (imageMode == null) {

            throw new IllegalArgumentException(
                    "O modo de processamento não foi informado."
            );
        }
    }

    /**
     * Configura a qualidade de renderização.
     */
    private void configureRenderingQuality(
            Graphics2D graphics
    ) {

        graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_ALPHA_INTERPOLATION,
                RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY
        );
    }

    /**
     * Retorna a cor de fundo conforme o modo.
     */
    private Color getBackgroundColor(
            ImageMode imageMode
    ) {

        return switch (imageMode) {

            case MARKETPLACE -> Color.WHITE;

            case CATALOGO -> new Color(
                    245,
                    245,
                    245
            );

            case TRANSPARENTE -> new Color(
                    0,
                    0,
                    0,
                    0
            );
        };
    }

    /**
     * Retorna a porcentagem de ocupação do produto.
     */
    private double getProductOccupancy(
            ImageMode imageMode
    ) {

        return switch (imageMode) {

            case MARKETPLACE -> MARKETPLACE_OCCUPANCY;

            case CATALOGO -> CATALOG_OCCUPANCY;

            case TRANSPARENTE -> TRANSPARENT_OCCUPANCY;
        };
    }

    /**
     * Identifica os limites da área visível do produto,
     * ignorando pixels transparentes.
     *
     * O cálculo utiliza o canal Alpha da imagem.
     */
    private Rectangle calculateProductBounds(
            BufferedImage productImage
    ) {

        int imageWidth = productImage.getWidth();
        int imageHeight = productImage.getHeight();

        int minX = imageWidth;
        int minY = imageHeight;

        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < imageHeight; y++) {

            for (int x = 0; x < imageWidth; x++) {

                int pixel = productImage.getRGB(x, y);

                int alpha = (pixel >>> 24) & 0xFF;

                // Considera apenas pixels suficientemente visíveis.
                if (alpha > ALPHA_THRESHOLD) {

                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);

                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        // Verifica se existe algum produto visível.
        if (maxX < minX || maxY < minY) {

            throw new IllegalArgumentException(
                    "A imagem não contém pixels visíveis."
            );
        }

        return new Rectangle(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
        );
    }
}