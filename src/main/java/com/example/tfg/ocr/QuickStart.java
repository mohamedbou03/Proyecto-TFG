package com.example.tfg.ocr;

import com.google.cloud.documentai.v1.Document;
import com.google.cloud.documentai.v1.DocumentProcessorServiceClient;
import com.google.cloud.documentai.v1.DocumentProcessorServiceSettings;
import com.google.cloud.documentai.v1.ProcessRequest;
import com.google.cloud.documentai.v1.ProcessResponse;
import com.google.cloud.documentai.v1.RawDocument;
import com.google.protobuf.ByteString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

public class QuickStart {

    public static void main(String[] args)
            throws IOException, InterruptedException, ExecutionException, TimeoutException {

        // Variables a reemplazar
        String projectId = "trabajo-fin-de-grado-480317";
        String location = "eu"; // "us" o "eu"
        String processorId = "597b70cf152e128e";
        String filePath = "C:\\Users\\mohag\\Desktop\\AlbaranesRoly\\albaran4roly.pdf";

        quickStart(projectId, location, processorId, filePath);
    }

    public static void quickStart(
            String projectId, String location, String processorId, String filePath)
            throws IOException, InterruptedException, ExecutionException, TimeoutException {

        String endpoint = String.format("%s-documentai.googleapis.com:443", location);
        DocumentProcessorServiceSettings settings =
                DocumentProcessorServiceSettings.newBuilder().setEndpoint(endpoint).build();

        try (DocumentProcessorServiceClient client = DocumentProcessorServiceClient.create(settings)) {

            String name = String.format(
                    "projects/%s/locations/%s/processors/%s",
                    projectId, location, processorId
            );

            // Leer el archivo PDF
            byte[] fileData = Files.readAllBytes(Paths.get(filePath));
            ByteString content = ByteString.copyFrom(fileData);

            RawDocument document = RawDocument.newBuilder()
                    .setContent(content)
                    .setMimeType("application/pdf")
                    .build();

            // Preparar request
            ProcessRequest request = ProcessRequest.newBuilder()
                    .setName(name)
                    .setRawDocument(document)
                    .build();

            ProcessResponse result = client.processDocument(request);
            Document document1 = result.getDocument();

            System.out.println("=== ENTIDADES DETECTADAS ===");

            for (Document.Entity entity : document1.getEntitiesList()) {

                String tipo = entity.getType();
                String valor = entity.getMentionText();
                float confianza = entity.getConfidence();

                System.out.printf(
                        "Tipo: %s | Valor: %s | Confianza: %.2f%n",
                        tipo, valor, confianza
                );

                // Sí es una entidad compuesta (líneas)
                if (!entity.getPropertiesList().isEmpty()) {
                    System.out.println("  Subcampos:");
                    for (Document.Entity prop : entity.getPropertiesList()) {
                        System.out.printf(
                                "   - %s : %s%n",
                                prop.getType(),
                                prop.getMentionText()
                        );
                    }
                }
            }

        }
    }
}
