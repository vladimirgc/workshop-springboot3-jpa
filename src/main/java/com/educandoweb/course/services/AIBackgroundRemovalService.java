package com.educandoweb.course.services;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;

import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Map;

@Service
public class AIBackgroundRemovalService {

    private static final float[] MEAN = {
            0.485f,
            0.456f,
            0.406f
    };

    private static final float[] STD = {
            0.229f,
            0.224f,
            0.225f
    };

    @Value("${ai.model.path}")
    private String modelPath;

    @Value("${ai.model.input-size:1024}")
    private int inputSize;

    private OrtEnvironment environment;

    private OrtSession session;

    private String inputName;

    /**
     * Inicializa o modelo uma única vez.
     */
    @PostConstruct
    public void initializeModel() {

        try {

            Path path = Path.of(modelPath)
                    .toAbsolutePath()
                    .normalize();

            if (!Files.isRegularFile(path)) {

                throw new IllegalStateException(
                        "Modelo ONNX não encontrado: " + path
                );
            }

            environment = OrtEnvironment.getEnvironment();

            try (OrtSession.SessionOptions options =
                         new OrtSession.SessionOptions()) {

                session = environment.createSession(
                        path.toString(),
                        options
                );
            }

            inputName = session.getInputNames()
                    .iterator()
                    .next();

            System.out.println(
                    "Modelo BiRefNet carregado: " + path
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Erro ao inicializar o modelo BiRefNet.",
                    exception
            );
        }
    }

    /**
     * Remove o fundo da fotografia.
     *
     * @param originalImage fotografia original
     * @return imagem ARGB com fundo transparente
     */
    public BufferedImage removeBackground(
            BufferedImage originalImage
    ) throws OrtException {

        if (originalImage == null) {

            throw new IllegalArgumentException(
                    "A imagem original não foi informada."
            );
        }

        if (session == null) {

            throw new IllegalStateException(
                    "O modelo BiRefNet não está inicializado."
            );
        }

        BufferedImage resizedImage = resizeImage(
                originalImage,
                inputSize,
                inputSize
        );

        float[] inputData = preprocessImage(
                resizedImage
        );

        long[] inputShape = {
                1,
                3,
                inputSize,
                inputSize
        };

        float[][] mask;

        try (OnnxTensor inputTensor =
                     OnnxTensor.createTensor(
                             environment,
                             FloatBuffer.wrap(inputData),
                             inputShape
                     )) {

            Map<String, OnnxTensor> inputs = Map.of(
                    inputName,
                    inputTensor
            );

            try (OrtSession.Result result =
                         session.run(inputs)) {

                Object output = result.get(0).getValue();

                float[][][][] outputData =
                        (float[][][][]) output;

                mask = outputData[0][0];
            }
        }

        BufferedImage alphaMask = createAlphaMask(mask);

        BufferedImage resizedMask = resizeImage(
                alphaMask,
                originalImage.getWidth(),
                originalImage.getHeight()
        );

        return applyAlphaMask(
                originalImage,
                resizedMask
        );
    }

    /**
     * Prepara os pixels para o modelo BiRefNet.
     *
     * Formato: NCHW
     * Shape: [1, 3, 1024, 1024]
     */
    private float[] preprocessImage(
            BufferedImage image
    ) {

        int width = image.getWidth();
        int height = image.getHeight();

        int channelSize = width * height;

        float[] inputData = new float[
                3 * channelSize
        ];

        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                int rgb = image.getRGB(x, y);

                float red =
                        ((rgb >> 16) & 0xFF) / 255.0f;

                float green =
                        ((rgb >> 8) & 0xFF) / 255.0f;

                float blue =
                        (rgb & 0xFF) / 255.0f;

                int index = y * width + x;

                inputData[index] =
                        (red - MEAN[0]) / STD[0];

                inputData[channelSize + index] =
                        (green - MEAN[1]) / STD[1];

                inputData[2 * channelSize + index] =
                        (blue - MEAN[2]) / STD[2];
            }
        }

        return inputData;
    }

    /**
     * Converte a saída da IA em máscara de transparência.
     *
     * O modelo INT8 escolhido já retorna valores
     * normalizados entre 0 e 1.
     */
    private BufferedImage createAlphaMask(
            float[][] mask
    ) {

        int height = mask.length;
        int width = mask[0].length;

        BufferedImage alphaMask = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_BYTE_GRAY
        );

        WritableRaster raster = alphaMask.getRaster();

        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                float probability = mask[y][x];

                probability = Math.max(
                        0.0f,
                        Math.min(1.0f, probability)
                );

                int alpha = Math.round(
                        probability * 255.0f
                );

                raster.setSample(
                        x,
                        y,
                        0,
                        alpha
                );
            }
        }

        return alphaMask;
    }

    /**
     * Aplica a máscara à imagem original.
     */
    private BufferedImage applyAlphaMask(
            BufferedImage originalImage,
            BufferedImage alphaMask
    ) {

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        BufferedImage outputImage = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_ARGB
        );

        WritableRaster maskRaster = alphaMask.getRaster();

        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                int rgb = originalImage.getRGB(x, y);

                int originalAlpha = (rgb >>> 24) & 0xFF;

                int maskAlpha = maskRaster.getSample(
                        x,
                        y,
                        0
                );

                int finalAlpha = Math.round(
                        originalAlpha * maskAlpha / 255.0f
                );

                int argb =
                        (finalAlpha << 24)
                        | (rgb & 0x00FFFFFF);

                outputImage.setRGB(
                        x,
                        y,
                        argb
                );
            }
        }

        return outputImage;
    }

    /**
     * Redimensiona uma imagem.
     */
    private BufferedImage resizeImage(
            BufferedImage originalImage,
            int targetWidth,
            int targetHeight
    ) {

        int imageType = originalImage.getType() ==
                BufferedImage.TYPE_BYTE_GRAY
                ? BufferedImage.TYPE_BYTE_GRAY
                : BufferedImage.TYPE_INT_ARGB;

        BufferedImage resizedImage = new BufferedImage(
                targetWidth,
                targetHeight,
                imageType
        );

        Graphics2D graphics =
                resizedImage.createGraphics();

        try {

            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            graphics.drawImage(
                    originalImage,
                    0,
                    0,
                    targetWidth,
                    targetHeight,
                    null
            );

        } finally {

            graphics.dispose();
        }

        return resizedImage;
    }

    /**
     * Libera a sessão ONNX quando a aplicação encerrar.
     */
    @PreDestroy
    public void closeModel() {

        if (session != null) {

            try {

                session.close();

            } catch (OrtException exception) {

                System.err.println(
                        "Erro ao fechar sessão ONNX: "
                        + exception.getMessage()
                );
            }
        }
    }
}