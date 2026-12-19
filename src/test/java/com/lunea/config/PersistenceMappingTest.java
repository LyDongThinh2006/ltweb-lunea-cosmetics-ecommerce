package com.lunea.config;

import jakarta.persistence.Entity;
import java.util.HashSet;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceMappingTest {
    @Test
    void persistenceXmlIsWellFormedAndRegistersEachEntityOnce() throws Exception {
        try (var stream = getClass().getResourceAsStream("/META-INF/persistence.xml")) {
            assertNotNull(stream, "Thiếu persistence.xml");
            var document = DocumentBuilderFactory.newDefaultNSInstance().newDocumentBuilder().parse(stream);
            var mappings = document.getElementsByTagNameNS("https://jakarta.ee/xml/ns/persistence", "class");
            assertTrue(mappings.getLength() > 0, "Thiếu khai báo entity trong persistence.xml");

            var registered = new HashSet<String>();
            for (int index = 0; index < mappings.getLength(); index++) {
                String entity = mappings.item(index).getTextContent().trim();
                assertTrue(registered.add(entity), () -> "Entity bị khai báo trùng: " + entity);
                Class<?> type = Class.forName(entity, false, getClass().getClassLoader());
                assertTrue(type.isAnnotationPresent(Entity.class), () -> "Thiếu @Entity: " + entity);
            }
        }
    }
}
