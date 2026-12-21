package com.educandoweb.course.resources;

import com.educandoweb.course.entities.enums.ImageMode;
import com.educandoweb.course.services.MarketplaceService;

import ai.onnxruntime.OrtException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/images")
public class ImageResource {

    private final MarketplaceService marketplaceService;

    public ImageResource(MarketplaceService marketplaceService) {
        this.marketplaceService = marketplaceService;
    }

    /**
     * Verifica se o servico esta funcionando.
     */
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {

        return ResponseEntity.ok(
                "Servico de processamento de imagens funcionando!"
        );
    }

    /**
     * Processa uma fotografia utilizando inteligencia artificial.
     *
     * Parametros:
     * file: fotografia original
     * mode: MARKETPLACE, CATALOG ou TRANSPARENT
     * imageSize: 1000, 1200, 1600 ou 2000
     * occupancy: 0.60 ate 0.95
     * enhanceLighting: true ou false
     */
    @PostMapping(
            value = "/process",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<byte[]> processImage(
            @RequestParam("file") MultipartFile file,

            @RequestParam(
                    value = "mode",
                    defaultValue = "MARKETPLACE"
            ) ImageMode mode,

            @RequestParam(
                    value = "imageSize",
                    defaultValue = "1600"
            ) int imageSize,

            @RequestParam(
                    value = "occupancy",
                    defaultValue = "0.85"
            ) double occupancy,

            @RequestParam(
                    value = "enhanceLighting",
                    defaultValue = "false"
            ) boolean enhanceLighting

    ) throws IOException, OrtException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Limite de 20 MB.
        if (file.getSize() > 20L * 1024 * 1024) {

            return ResponseEntity
                    .status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .build();
        }

        // Valida a resolucao.
        if (imageSize != 1000
                && imageSize != 1200
                && imageSize != 1600
                && imageSize != 2000) {

            return ResponseEntity.badRequest().build();
        }

        // Valida a ocupacao.
        if (!Double.isFinite(occupancy)
                || occupancy < 0.60
                || occupancy > 0.95) {

            return ResponseEntity.badRequest().build();
        }

        // Executa o processamento completo.
        byte[] processedImage =
                marketplaceService.processProductImage(
                        file.getBytes(),
                        mode,
                        imageSize,
                        occupancy,
                        enhanceLighting
                );

        boolean transparent =
                mode == ImageMode.TRANSPARENTE;

        String extension = transparent ? "png" : "jpg";

        MediaType contentType = transparent
                ? MediaType.IMAGE_PNG
                : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"product."
                                + extension + "\""
                )
                .contentType(contentType)
                .body(processedImage);
    }
}