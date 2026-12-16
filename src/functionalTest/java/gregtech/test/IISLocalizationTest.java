package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.OrePrefixes;

class IISLocalizationTest {

    @Test
    void toolHeadsHaveEnglishAndRussianNames() throws Exception {
        for (String locale : new String[] { "en_US", "ru_RU" }) {
            Map<String, String> translations = new HashMap<>();
            try (var stream = getClass().getResourceAsStream("/assets/gregtech/lang/" + locale + ".lang")) {
                assertNotNull(stream);
                try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    for (String line; (line = reader.readLine()) != null;) {
                        if (line.startsWith("#")) continue;
                        String[] entry = line.split("=", 2);
                        if (entry.length == 2) translations.put(entry[0], entry[1]);
                    }
                }
            }
            for (OrePrefixes prefix : OrePrefixes.VALUES) {
                if (!prefix.getName()
                    .startsWith("toolHead") && prefix != OrePrefixes.handleMallet) continue;
                String key = prefix.getOreprefixKey();
                String template = translations.get(key);
                assertTrue(template != null && template.contains("%s"), locale + ": missing material name for " + key);
            }
        }
    }
}
