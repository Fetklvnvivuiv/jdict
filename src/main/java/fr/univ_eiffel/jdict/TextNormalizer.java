package fr.univ_eiffel.jdict;

import java.text.Normalizer;

/**
 * Met un mot en majuscules sans accents : "congrès" donne "CONGRES".
 */
public class TextNormalizer {

    /**
     * Renvoie le mot en majuscules et sans accents.
     *
     * @param word le mot à transformer
     * @return le mot en majuscules et sans accents
     */
    public static String normalize(String word) {
        // NFD sépare chaque lettre de son accent, et \p{M} enlève tous les accents
        String separated = Normalizer.normalize(word, Normalizer.Form.NFD);
        String withoutAccents = separated.replaceAll("\\p{M}", "");
        return withoutAccents.toUpperCase();
    }
}
