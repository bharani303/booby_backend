package com.gmail.merikbest2015.ecommerce;

import com.gmail.merikbest2015.ecommerce.service.DatabaseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EcommerceApplicationTests {

    @Autowired
    private DatabaseService databaseService;

    @Test
    void contextLoads() {
    }


    @Test
    public void testMongoDbCrudOperations() {
        String testCollection = "test_crud_collection";
        
        // 1. Create & Save document
        Map<String, Object> item = new HashMap<>();
        item.put("name", "Test Furniture");
        item.put("price", 199.99);
        
        Map<String, Object> saved = databaseService.add(testCollection, item);
        assertNotNull(saved);
        
        String id = (String) saved.get("id");
        assertNotNull(id);
        assertEquals("Test Furniture", saved.get("name"));
        
        // 2. Read list and find the saved document
        List<Map<String, Object>> list = databaseService.getList(testCollection);
        boolean found = false;
        for (Map<String, Object> doc : list) {
            if (id.equals(doc.get("id"))) {
                found = true;
                assertEquals("Test Furniture", doc.get("name"));
                break;
            }
        }
        assertTrue(found, "Document should be saved and found in MongoDB collection");
        
        // 3. Update the document
        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("price", 299.99);
        Map<String, Object> updated = databaseService.update(testCollection, id, updatePayload);
        
        assertNotNull(updated);
        assertEquals(299.99, updated.get("price"));
        assertEquals("Test Furniture", updated.get("name"));
        
        // 4. Delete the document
        boolean deleted = databaseService.delete(testCollection, id);
        assertTrue(deleted);
        
        // Verify deletion
        List<Map<String, Object>> postDeleteList = databaseService.getList(testCollection);
        boolean foundPostDelete = false;
        for (Map<String, Object> doc : postDeleteList) {
            if (id.equals(doc.get("id"))) {
                foundPostDelete = true;
                break;
            }
        }
        assertFalse(foundPostDelete, "Document should be permanently deleted from MongoDB");
    }
}
