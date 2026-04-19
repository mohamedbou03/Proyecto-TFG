package com.example.tfg.service.Albaran;

import com.example.tfg.model.Albaran.Albaran;
import com.example.tfg.model.Albaran.AlbaranLinea;
import com.google.cloud.documentai.v1.*;
import com.google.protobuf.ByteString;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OCRService {

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.processor-id}")
    private String processorId;

    @Value("${gcp.location:eu}") // Si no existe la propiedad, usa "eu" por defecto
    private String location;

    public Albaran procesarYConstruirAlbaran(MultipartFile archivo) throws IOException {
        String endpoint = location + "-documentai.googleapis.com:443";

        try (DocumentProcessorServiceClient client =
                     DocumentProcessorServiceClient.create(
                             DocumentProcessorServiceSettings.newBuilder()
                                     .setEndpoint(endpoint)
                                     .build())) {

            String name = String.format(
                    "projects/%s/locations/%s/processors/%s",
                    projectId, location, processorId);


            ByteString content = ByteString.copyFrom(archivo.getBytes());

            RawDocument rawDocument = RawDocument.newBuilder()
                    .setContent(content)
                    .setMimeType("application/pdf")
                    .build();

            ProcessRequest request = ProcessRequest.newBuilder()
                    .setName(name)
                    .setRawDocument(rawDocument)
                    .build();

            ProcessResponse response = client.processDocument(request);
            Document document = response.getDocument();

            // Crear albarán
            Albaran albaran = new Albaran();
            albaran.setProcesado(false);
            albaran.setTextoCompleto(document.getText());

            List<AlbaranLinea> lineas = new ArrayList<>();
            List<Double> confs = new ArrayList<>();
            boolean nAlbaranAsignado = false;

            for (Document.Entity entity : document.getEntitiesList()) {

                String tipo = entity.getType().toLowerCase();
                entity.getMentionText();
                String valor = entity.getMentionText().trim();
                float confianza = entity.getConfidence();

                // Cabecera
                switch (tipo) {
                    case "albaran":
                        // Recorremos las propiedades de la entidad albaran
                        for (Document.Entity prop : entity.getPropertiesList()) {
                            String tipoProp = prop.getType().toLowerCase();
                            prop.getMentionText();
                            String valorProp = prop.getMentionText().trim();

                            switch (tipoProp) {

                                case "fecha":
                                    try {
                                        albaran.setFechaBruto(LocalDate.parse(valorProp, DateTimeFormatter.ofPattern("dd/MM/yy")));
                                    } catch (Exception ignored) {
                                        albaran.setFechaBruto(LocalDate.now());
                                    }
                                    break;
                                case "proveedor":
                                    albaran.setProveedorBruto(valorProp.toUpperCase());
                                    break;
                                case "n_albaran":
                                    if (!nAlbaranAsignado) {
                                        albaran.setNAlbaranBruto(valorProp.toUpperCase()); // ✅ aquí cambio a valorProp
                                            nAlbaranAsignado = true;
                                    }
                                    break;
                            }
                        }
                        continue;


                }

                // Líneas de producto
                if ("linea_producto".equals(tipo)) {

                    AlbaranLinea linea = new AlbaranLinea();
                    linea.setAlbaran(albaran); // ✅ asignar relación bidireccional
                    linea.setTipoEntidadOriginal(tipo);

                    for (Document.Entity prop : entity.getPropertiesList()) {
                        String t = prop.getType().toLowerCase();
                        String v = prop.getMentionText();

                        switch (t) {
                            case "cantidad":
                                try {
                                    String c = v.replace(",", ".");
                                    linea.setCantidadBruto(Integer.parseInt(c.split("\\.")[0]));
                                } catch (NumberFormatException ignored) {}
                                break;
                            case "categoria": linea.setCategoriaBruto(v.toUpperCase()); break;
                            case "color": linea.setColorBruto(v.toUpperCase()); break;
                            case "genero": linea.setGeneroBruto(v.toUpperCase()); break;
                            case "modelo": linea.setModeloBruto(v.toUpperCase()); break;
                            case "referencia": linea.setReferenciaBruto(v.toUpperCase()); break;
                            case "subcategoria": linea.setSubcategoriaBruto(v.toUpperCase()); break;
                            case "talla": linea.setTallaBruto(v.toUpperCase()); break;
                        }
                    }

                    linea.setConfianza(BigDecimal.valueOf(confianza));
                    lineas.add(linea);
                    confs.add((double) confianza);
                }
            }

            // Relacionar todas las líneas con el albarán
            albaran.setLineas(lineas);

            // Confianza media
            double media = confs.stream().mapToDouble(d -> d != null ? d : 0).average().orElse(0);
            albaran.setConfianzaMedia(BigDecimal.valueOf(media));

            // Defaults
            if (albaran.getProveedorBruto() == null) albaran.setProveedorBruto("DESCONOCIDO");
            if (albaran.getFechaBruto() == null) albaran.setFechaBruto(LocalDate.now());

            return albaran;
        }
    }
}
