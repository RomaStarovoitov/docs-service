package ru.starovoitov.docsservice.utility;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.starovoitov.docsservice.dto.request.DocumentRecord;
import ru.starovoitov.docsservice.dto.response.DocumentDto;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Component
public class DocumentGeneratorApp implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DocumentGeneratorApp.class);

    private static final String EXTERNAL_CONFIG_PATH = "./parameters.properties";

    public static void main(String[] args) {
        SpringApplication.run(DocumentGeneratorApp.class, args);
    }

    @Override
    public void run(String... args) throws Exception {


        Properties props = new Properties();

        try (FileInputStream externalFis = new FileInputStream(EXTERNAL_CONFIG_PATH)) {
            props.load(externalFis);
        } catch (IOException ex) {
            InputStream internalStream = this.getClass().getClassLoader().getResourceAsStream("parameters.properties");
            if (internalStream != null) {
                props.load(internalStream);
            } else {
                throw new IOException("Ни внешний, ни встроенный файл параметров не найдены.", ex);
            }
        }

        int N = Integer.parseInt(props.getProperty("N"));
        String apiUrl = props.getProperty("api.base.url");
        RestTemplate restTemplate = new RestTemplate();

        for (int i = 0; i < N; i++) {
            DocumentRecord newDoc = new DocumentRecord("Automated Generator", "Test Document " + (i + 1));
            try {
                DocumentDto createdDoc = restTemplate.postForObject(apiUrl, newDoc, DocumentDto.class);
                log.info("Создан документ №{}: ID={}, Заголовок={}", i + 1, createdDoc.getId(), createdDoc.getTitle());
            } catch (Exception e) {
                log.error("Ошибка при создании документа №{}: {}", i + 1, e.getMessage(), e);
            }
        }
    }

}
