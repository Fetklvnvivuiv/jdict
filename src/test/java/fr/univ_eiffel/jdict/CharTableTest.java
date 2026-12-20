package fr.univ_eiffel.jdict;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** Tests du comptage des lettres et des digrammes (comme QU). */
class CharTableTest {

    @Test
    void quIsDetectedAndLettersAreNotCountedTwice() {
        // texte très court : on demande au moins 5 apparitions pour ne garder que le Q
        CharTable table = new CharTable(0.9, 5);
        table.count("quatre quiche quelque qui");

        assertEquals(List.of("QU"), table.digrams());
        Map<String, Long> frequencies = table.frequencies();
        assertEquals(5, frequencies.get("QU"));
        // tous les Q sont suivis d'un U, donc il ne reste aucun Q tout seul
        assertFalse(frequencies.containsKey("Q"));
    }

    @Test
    void onlyLettersFromAToZAreKept() {
        CharTable table = new CharTable();
        table.count("Œuvre, cœur, Ærø, été 2026 !");

        for (String key : table.frequencies().keySet()) {
            assertTrue(key.matches("[A-Z]+"), "clé inattendue : " + key);
        }
        // les E : 1 dans œuvre et 2 dans été
        assertEquals(3, table.frequencies().get("E"));
    }
}
