package fr.univ_eiffel.jdict.wiktionary;

import java.util.List;
import java.util.Map;

/**
 * Un mot avec ses définitions, rangées par type de mot. En JSON :
 * {"title":"plage","definitions":{"nom":[...],"verbe":[...]}}
 *
 * @param title le mot
 * @param definitions les définitions, rangées par nature
 */
public record WordEntry(String title, Map<String, List<String>> definitions) {

    public WordEntry {
        if (title == null || definitions == null) {
            throw new IllegalArgumentException("Un mot doit avoir un titre et des définitions");
        }
        if (title.trim().isEmpty()) {
            throw new IllegalArgumentException("Un mot ne peut pas être vide");
        }
    }
}
