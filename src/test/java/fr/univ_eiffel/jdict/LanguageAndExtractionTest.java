package fr.univ_eiffel.jdict;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import fr.univ_eiffel.jdict.language.EnglishRules;
import fr.univ_eiffel.jdict.language.FrenchRules;
import fr.univ_eiffel.jdict.language.Languages;
import fr.univ_eiffel.jdict.wiktionary.WikiDefinitionExtractor;

/** Tests des mots sans accents, des règles des langues et de la lecture des définitions. */
class LanguageAndExtractionTest {

    @Test
    void normalizeRemovesDiacriticsAndUppercases() {
        assertEquals("CONGRES", TextNormalizer.normalize("congrès"));
        assertEquals("CONGRES", TextNormalizer.normalize("Congrès"));
        assertEquals("ETRE", TextNormalizer.normalize("être"));
    }

    @Test
    void frenchRulesKeepOnlyPartsOfSpeech() {
        FrenchRules rules = new FrenchRules();
        assertTrue(rules.isLanguageHeading("{{langue|fr}}"));
        assertEquals("nom", rules.partOfSpeech("{{s|nom|fr}}"));
        assertEquals("nom propre", rules.partOfSpeech("{{s|nom propre|fr}}"));
        assertEquals("verbe", rules.partOfSpeech("{{s|verbe|fr|flexion}}"));
        assertNull(rules.partOfSpeech("{{s|étymologie}}"));
        assertNull(rules.partOfSpeech("{{s|synonymes}}"));
        assertNull(rules.partOfSpeech("{{s|notes}}"));
        assertNull(rules.partOfSpeech("{{s|variantes orthographiques}}"));
        assertEquals("variante typographique", rules.partOfSpeech("{{s|variante typographique|fr}}"));
    }

    @Test
    void englishRulesKeepOnlyPartsOfSpeech() {
        EnglishRules rules = new EnglishRules();
        assertTrue(rules.isLanguageHeading("english"));
        assertEquals("noun", rules.partOfSpeech("noun"));
        assertEquals("determiner", rules.partOfSpeech("determiner"));
        assertNull(rules.partOfSpeech("etymology 1"));
        assertNull(rules.partOfSpeech("pronunciation"));
    }

    @Test
    void examplesAndQuotationsAreNotDefinitions() {
        FrenchRules rules = new FrenchRules();
        assertTrue(rules.isDefinitionLine("# Une définition."));
        assertTrue(rules.isDefinitionLine("## Une sous-définition."));
        assertFalse(rules.isDefinitionLine("#* ''Un exemple.''"));
        assertFalse(rules.isDefinitionLine("#: An example of use."));
        assertFalse(rules.isDefinitionLine("* une liste"));
    }

    @Test
    void unknownLanguageIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Languages.forCode("xx"));
    }

    @Test
    void extractorKeepsOnlyTheRequestedLanguage() {
        String page = "== {{langue|fr}} ==\n"
                + "=== {{S|étymologie}} ===\n"
                + "# ceci n'est pas une définition\n"
                + "=== {{S|nom|fr}} ===\n"
                + "# [[étendue|Étendue]] de [[sable]].\n"
                + "#* ''Un exemple à ignorer.''\n"
                + "==== {{S|synonymes}} ====\n"
                + "* [[grève]]\n"
                + "=== {{S|verbe|fr|flexion}} ===\n"
                + "# ''Première personne du singulier de'' [[plager]].\n"
                + "== {{langue|de}} ==\n"
                + "=== {{S|verbe|de|flexion}} ===\n"
                + "# définition allemande à ignorer";

        Map<String, List<String>> definitions =
                new WikiDefinitionExtractor(new FrenchRules()).extract(page);

        assertEquals(List.of("nom", "verbe"), new ArrayList<>(definitions.keySet()));
        assertEquals(List.of("[[étendue|Étendue]] de [[sable]]."), definitions.get("nom"));
        assertEquals(1, definitions.get("verbe").size());
    }
}
