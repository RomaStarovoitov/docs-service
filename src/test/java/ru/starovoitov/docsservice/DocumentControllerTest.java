package ru.starovoitov.docsservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.starovoitov.docsservice.dto.request.DocumentRecord;
import ru.starovoitov.docsservice.dto.request.DocumentSubmitOrApproveRecord;
import ru.starovoitov.docsservice.dto.request.IdsRequest;
import ru.starovoitov.docsservice.enums.DocumentStatus;
import ru.starovoitov.docsservice.model.document.DocumentsEntity;
import ru.starovoitov.docsservice.repository.document.DocumentRepository;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

//    @MockBean
//    private DocumentService documentService;

    @Autowired
    private DocumentRepository documentRepository;

    // ==== 1. Happy path: создание, submit, approve одного документа ====

    @Test
    void testCreateSubmitApproveSingleDocument() throws Exception {
        var docRequest = new DocumentRecord("Author", "Test Title");
//        when(documentService.createDocument(any())).thenReturn(savedEntity);

        // Создание
        MvcResult result = mockMvc
                .perform(post("/api/documents")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(docRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Title"))
                .andExpect(jsonPath("$.status").value(DocumentStatus.DRAFT.toString()))
                .andExpect(jsonPath("$.author").value("Author"))
                .andReturn();
        String content = result.getResponse().getContentAsString();
        DocumentsEntity savedDocFromTest = objectMapper.readValue(content, DocumentsEntity.class);

        var submitRecord = new DocumentSubmitOrApproveRecord(savedDocFromTest.getId(), "userTest");
//        when(documentService.submitDocument(any())).thenReturn(true);
        mockMvc.perform(post("/api/documents/submit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(submitRecord)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        var updatedSubmitDocument = documentRepository.findById(savedDocFromTest.getId())
                .orElseThrow(() -> new AssertionError("Документ не найден в базе"));

        assertEquals(DocumentStatus.SUBMITTED.toString(), updatedSubmitDocument.getStatus());

        // Approve
        var approveRecord = new DocumentSubmitOrApproveRecord(savedDocFromTest.getId(), "userTest");
//        when(documentService.approveDocument(any())).thenReturn(true);
        mockMvc.perform(post("/api/documents/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(approveRecord)))
                .andExpect(status().isOk()).andExpect(content().string("true"));

        var updatedApproveDocument = documentRepository.findById(savedDocFromTest.getId())
                .orElseThrow(() -> new AssertionError("Документ не найден в базе"));

        assertEquals(DocumentStatus.APPROVED.toString(), updatedApproveDocument.getStatus());
    }

    @Test
    void testBatchSubmit_AllSuccessful() throws Exception {
        var idsRequest = new IdsRequest();
        idsRequest.setIds(new ArrayList<>());
        var batchSize = 3;

        var docRequest = new DocumentRecord("Author", "Test Title BatchSubmit");
        for (int i = 0; i < batchSize; i++) {
            String res = mockMvc
                    .perform(post("/api/documents")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(docRequest)))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            DocumentsEntity savedDocFromTest = objectMapper.readValue(res, DocumentsEntity.class);
            idsRequest.getIds().add(savedDocFromTest.getId());
        }

//        when(documentService.submitDocument(any())).thenReturn(true);

        mockMvc.perform(post("/api/documents/submit-batch")
                .header("initiator", "Submit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(idsRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].result").value("успешно"))
                .andExpect(jsonPath("$[1].result").value("успешно"))
                .andExpect(jsonPath("$[2].result").value("успешно"));
    }

    // ==== 3. Пакетный approve — частичные результаты (успех + конфликт) ====

    @Test
    void testBatchApprove_PartialResults() throws Exception {
        var idsRequest = new IdsRequest();
        idsRequest.setIds(new ArrayList<>());
        var batchSize = 3;

        var docRequest = new DocumentRecord("Author", "Test Title BatchApprove");
        for (int i = 0; i < batchSize; i++) {
            String res = mockMvc
                    .perform(post("/api/documents")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(docRequest)))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            DocumentsEntity savedDocFromTest = objectMapper.readValue(res, DocumentsEntity.class);
            idsRequest.getIds().add(savedDocFromTest.getId());
            if (i != 1) {
                var submitRecord = new DocumentSubmitOrApproveRecord(savedDocFromTest.getId(), "userTest");
                mockMvc.perform(post("/api/documents/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitRecord)));
            }
        }

        mockMvc.perform(post("/api/documents/approve-batch")
                .header("initiator", "Approve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(idsRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].result").value("успешно"))
                .andExpect(jsonPath("$[1].result").value("конфликт"))
                .andExpect(jsonPath("$[2].result").value("успешно"));
    }
}