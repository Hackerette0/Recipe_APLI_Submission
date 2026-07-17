package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

@Service
public class XmlBulkIngestService {

    private static final int BATCH_SIZE = 2000;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL =
            "INSERT INTO items (name, category, price, quantity) VALUES (?, ?, ?, ?)";

    public long ingestGzipXml(InputStream rawInputStream) throws Exception {
        long totalInserted = 0;

        try (GZIPInputStream gzipIn = new GZIPInputStream(rawInputStream, 65536)) {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);

            XMLStreamReader reader = factory.createXMLStreamReader(gzipIn);

            List<Object[]> batch = new ArrayList<>(BATCH_SIZE);

            String currentTag = null;
            String name = null, category = null;
            Double price = null;
            Integer quantity = null;

            while (reader.hasNext()) {
                int event = reader.next();

                if (event == XMLStreamConstants.START_ELEMENT) {
                    currentTag = reader.getLocalName();

                } else if (event == XMLStreamConstants.CHARACTERS && currentTag != null) {
                    String text = reader.getText().trim();
                    if (text.isEmpty()) continue;

                    switch (currentTag) {
                        case "name" -> name = text;
                        case "category" -> category = text;
                        case "price" -> price = Double.parseDouble(text);
                        case "quantity" -> quantity = Integer.parseInt(text);
                    }

                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    if (reader.getLocalName().equals("item")) {
                        batch.add(new Object[]{name, category, price, quantity});
                        name = null; category = null; price = null; quantity = null;

                        if (batch.size() >= BATCH_SIZE) {
                            jdbcTemplate.batchUpdate(INSERT_SQL, batch);
                            totalInserted += batch.size();
                            batch.clear();
                        }
                    }
                    currentTag = null;
                }
            }

            if (!batch.isEmpty()) {
                jdbcTemplate.batchUpdate(INSERT_SQL, batch);
                totalInserted += batch.size();
            }

            reader.close();
        }

        return totalInserted;
    }
}
