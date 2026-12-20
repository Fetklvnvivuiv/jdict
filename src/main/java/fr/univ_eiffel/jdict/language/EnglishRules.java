package fr.univ_eiffel.jdict.language;

import java.util.List;

/**
 * Les règles du Wiktionary anglais (titres comme "==English==" ou "===Noun===").
 */
public class EnglishRules implements LanguageRules {

    // les types de mots qu'on garde
    private static final List<String> NATURES = List.of(
            "noun", "proper noun", "verb", "adjective", "adverb", "pronoun",
            "preposition", "postposition", "conjunction", "interjection", "article",
            "determiner", "numeral", "number", "particle", "participle", "classifier",
            "contraction", "prefix", "suffix", "infix", "interfix", "circumfix", "affix",
            "combining form", "phrase", "prepositional phrase", "proverb",
            "abbreviation", "acronym", "initialism", "symbol", "letter", "punctuation mark");

    @Override
    public String code() {
        return "en";
    }

    @Override
    public boolean isLanguageHeading(String heading) {
        String text = removeTags(heading);
        return text.equals("english");
    }

    @Override
    public String partOfSpeech(String heading) {
        String name = removeTags(heading);
        if (NATURES.contains(name)) {
            return name;
        }
        return null;
    }

    // enlève ce qui est entre < et > dans le titre
    private static String removeTags(String heading) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < heading.length()) {
            char c = heading.charAt(i);
            int close = -1;
            if (c == '<') {
                close = heading.indexOf('>', i);
            }
            if (close != -1) {
                i = close + 1;
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString().trim();
    }
}
