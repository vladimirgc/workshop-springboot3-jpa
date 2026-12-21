package com.educandoweb.course.services;

import com.educandoweb.course.entities.enums.ImageMode;

import ai.onnxruntime.OrtException;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

@Service
public class MarketplaceService {

    private final AIBackgroundRemovalService backgroundRemovalService;

    private final ImageProcessingService imageProcessingService;

    private final ImageEnhancementService imageEnhancementService;

    public MarketplaceService(
            AIBackgroundRemovalService backgroundRemovalService,
            ImageProcessingService imageProcessingService,
            ImageEnhancementService imageEnhancementService
    ) {
        this.backgroundRemovalService = backgroundRemovalService;
        this.imageProcessingService = imageProcessingService;
        this.imageEnhancementService = imageEnhancementService;
    }

    /**
     * Processamento padrao.
     *
     * Mantem compatibilidade com o codigo existente.
     */
    public byte[] processProductImage(
            byte[] imageBytes,
            ImageMode imageMode
    ) throws IOException, OrtException {

        if (imageMode == null) {
            throw new IllegalArgumentException(
                    "O modo de processamento nao foi informado."
            );
        }

        double occupancy = switch (imageMode) {
            case MARKETPLACE -> 0.85;
            case CATALOGO -> 0.75;
            case TRANSPARENTE -> 0.90;
        };

        return processProductImage(
                imageBytes,
                imageMode,
                1600,
                occupancy,
                false
        );
    }

    /**
     * Processamento com tamanho e ocupacao personalizados.
     *
     * Mantem compatibilidade com chamadas anteriores.
     */
    public byte[] processProductImage(
            byte[] imageBytes,
            ImageMode imageMode,
            int imageSize,
            double occupancy
    ) throws IOException, OrtException {

        return processProductImage(
                imageBytes,
                imageMode,
                imageSize,
                occupancy,
                false
        );
    }

    /**
     * Processamento completo com melhoria opcional
     * de iluminacao.
     */
    public byte[] processProductImage(
            byte[] imageBytes,
            ImageMode imageMode,
            int imageSize,
            double occupancy,
            boolean enhanceLighting
    ) throws IOException, OrtException {

        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalArgumentException(
                    "Nenhuma imagem foi informada."
            );
        }

        if (imageMode == null) {
            throw new IllegalArgumentException(
                    "O modo de processamento nao foi informado."
            );
        }

        BufferedImage originalImage = ImageIO.read(
                new ByteArrayInputStream(imageBytes)
        );

        if (originalImage == null) {
            throw new IllegalArgumentException(
                    "Formato de imagem invalido ou nao suportado."
            );
        }

        // Remove o fundo utilizando BiRefNet.
        BufferedImage productImage =
                backgroundRemovalService.removeBackground(
                        originalImage
                );

        // Melhora a iluminacao somente quando solicitado.
        if (enhanceLighting) {

            productImage = imageEnhancementService.enhanceImage(
                    productImage
            );
        }

        // Aplica fundo, resolucao e ocupacao personalizados.
        return imageProcessingService.processImage(
                productImage,
                imageMode,
                imageSize,
                occupancy
        );
    }
}