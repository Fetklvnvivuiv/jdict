package fr.univ_eiffel.jdict.language;

import java.util.List;

/**
 * Les règles du Wiktionary français (titres comme "{{langue|fr}}" ou "{{S|nom|fr}}").
 */
public class FrenchRules implements LanguageRules {

    // les types de mots qu'on garde (le reste est ignoré)
    private static final List<String> NATURES = List.of(
            "nom", "prénom", "verbe", "adjectif", "adverbe", "pronom", "préposition",
            "postposition", "conjonction", "interjection", "article", "déterminant",
            "préfixe", "suffixe", "infixe", "interfixe", "circonfixe", "locution",
            "onomatopée", "particule", "lettre", "symbole", "numéral",
            "variante typographique");

    @Override
    public String code() {
        return "fr";
    }

    @Override
    public boolean isLanguageHeading(String heading) {
        if (heading.contains("{{langue|fr}}")) {
            return true;
        }
        if (heading.contains("{{-fr-}}")) {
            return true;
        }
        return false;
    }

    @Override
    public String partOfSpeech(String heading) {
        String name = sectionName(heading);
        if (name == null) {
            return null;
        }
        for (String nature : NATURES) {
            if (name.startsWith(nature)) {
                return name;
            }
        }
        return null;
    }

    // le nom écrit dans {{s|nom|fr}} ou {{-nom-}}, sinon null
    private static String sectionName(String heading) {
        // cas normal : {{s|nom|fr}}
        int start = heading.indexOf("{{s|");
        while (start != -1) {
            String text = readUntilSeparator(heading, start + 4);
            if (!text.isEmpty()) {
                return text.trim();
            }
            // vide : on cherche plus loin
            start = heading.indexOf("{{s|", start + 1);
        }

        // ancienne écriture : {{-nom-}}
        start = heading.indexOf("{{-");
        while (start != -1) {
            String text = readUntilSeparator(heading, start + 3);
            int lastDash = text.lastIndexOf('-');
            if (lastDash > 0) {
                return text.substring(0, lastDash).trim();
            }
            start = heading.indexOf("{{-", start + 1);
        }
        return null;
    }

    // lit le texte jusqu'au premier | ou }
    private static String readUntilSeparator(String heading, int start) {
        int end = start;
        while (end < heading.length()) {
            char c = heading.charAt(end);
            if (c == '|' || c == '}') {
                break;
            }
            end++;
        }
        return heading.substring(start, end);
    }
}
