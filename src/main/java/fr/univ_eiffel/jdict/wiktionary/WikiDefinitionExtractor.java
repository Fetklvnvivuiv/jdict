package fr.univ_eiffel.jdict.wiktionary;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import fr.univ_eiffel.jdict.language.LanguageRules;

/**
 * Récupère les définitions d'une page du Wiktionary, pour une langue.
 * Exemple de page :
 *   == {{langue|fr}} ==      la langue
 *   === {{S|nom|fr}} ===     le type de mot
 *   # une définition
 */
public class WikiDefinitionExtractor {

    // quand on n'est dans aucune section
    private static final int NO_LEVEL = -1;

    private LanguageRules rules;

    public WikiDefinitionExtractor(LanguageRules rules) {
        if (rules == null) {
            throw new IllegalArgumentException("Il faut des règles de langue");
        }
        this.rules = rules;
    }

    /**
     * Renvoie les définitions de la page, rangées par type de mot.
     *
     * @param wikiText le texte de la page
     * @return les définitions rangées par nature
     */
    public Map<String, List<String>> extract(String wikiText) {
        Map<String, List<String>> definitions = new LinkedHashMap<>();
        int languageLevel = NO_LEVEL;   // niveau de la section de la langue
        int natureLevel = NO_LEVEL;     // niveau du type de mot en cours
        String nature = null;           // type de mot en cours (nom, verbe...)

        String[] lines = wikiText.split("\n");
        for (String line : lines) {
            int level = headingLevel(line);

            if (level > 0) {
                String title = headingTitle(line, level).toLowerCase();

                if (rules.isLanguageHeading(title)) {
                    languageLevel = level;
                    natureLevel = NO_LEVEL;
                    nature = null;
                } else if (languageLevel != NO_LEVEL && level <= languageLevel) {
                    // une autre langue commence : on sort
                    languageLevel = NO_LEVEL;
                    natureLevel = NO_LEVEL;
                    nature = null;
                } else if (languageLevel != NO_LEVEL) {
                    // une sous-partie de notre langue
                    if (level <= natureLevel) {
                        // le type de mot d'avant est fini
                        natureLevel = NO_LEVEL;
                        nature = null;
                    }
                    String found = rules.partOfSpeech(title);
                    if (found != null) {
                        nature = found;
                        natureLevel = level;
                    }
                }
            } else {
                // du texte : est-ce une définition à garder ?
                String trimmed = line.strip();
                if (nature != null && rules.isDefinitionLine(trimmed)) {
                    String definition = removeHashes(trimmed);
                    if (!definition.isEmpty()) {
                        if (!definitions.containsKey(nature)) {
                            definitions.put(nature, new ArrayList<>());
                        }
                        definitions.get(nature).add(definition);
                    }
                }
            }
        }
        return definitions;
    }

    // niveau d'un titre = nombre de = autour ("=== Nom ===" donne 3), 0 si ce n'est pas un titre
    private static int headingLevel(String line) {
        String text = line.stripTrailing();

        int atStart = 0;
        while (atStart < text.length() && text.charAt(atStart) == '=') {
            atStart++;
        }
        if (atStart == 0) {
            return 0;
        }

        int atEnd = 0;
        while (atEnd < text.length() && text.charAt(text.length() - 1 - atEnd) == '=') {
            atEnd++;
        }

        // on garde le plus petit des deux
        int level = atStart;
        if (atEnd < level) {
            level = atEnd;
        }
        // il faut du texte entre les =
        if (2 * level > text.length()) {
            level = text.length() / 2;
        }
        return level;
    }

    private static String headingTitle(String line, int level) {
        String text = line.stripTrailing();
        String inside = text.substring(level, text.length() - level);
        return inside.trim();
    }

    private static String removeHashes(String line) {
        int start = 0;
        while (start < line.length() && line.charAt(start) == '#') {
            start++;
        }
        return line.substring(start).strip();
    }
}
