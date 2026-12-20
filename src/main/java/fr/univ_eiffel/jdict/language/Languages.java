package fr.univ_eiffel.jdict.language;

import java.util.List;

/**
 * Donne les règles d'une langue à partir de son code (une fabrique).
 */
public class Languages {

    // les langues qu'on sait lire
    private static final List<String> CODES = List.of("en", "fr");

    /**
     * Renvoie les règles de la langue.
     *
     * @param code le code de la langue ("fr" ou "en")
     * @return les règles de cette langue
     * @throws IllegalArgumentException si la langue n'est pas connue
     */
    public static LanguageRules forCode(String code) {
        if (code.equals("fr")) {
            return new FrenchRules();
        }
        if (code.equals("en")) {
            return new EnglishRules();
        }
        throw new IllegalArgumentException(
                "Langue non prise en charge : " + code + " (langues possibles : " + CODES + ")");
    }

    public static List<String> codes() {
        return CODES;
    }
}
