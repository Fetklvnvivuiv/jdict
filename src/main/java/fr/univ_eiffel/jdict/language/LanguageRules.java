package fr.univ_eiffel.jdict.language;

/**
 * Ce qui change d'une langue à l'autre. Chaque langue a sa classe.
 */
public interface LanguageRules {

    String code();

    /**
     * Vrai si ce titre est celui de notre langue, par exemple {{langue|fr}}.
     *
     * @param heading le titre de la section, en minuscules
     * @return vrai si c'est la section de notre langue
     */
    boolean isLanguageHeading(String heading);

    /**
     * Le type de mot (nom, verbe...) si ce titre en est un, sinon null.
     *
     * @param heading le titre de la section, en minuscules
     * @return la nature du mot, ou null
     */
    String partOfSpeech(String heading);

    /**
     * Vrai si la ligne est une définition (elle commence par #, mais pas #* ni #:).
     *
     * @param line la ligne à tester (sans espaces au début)
     * @return vrai si c'est une définition à garder
     */
    default boolean isDefinitionLine(String line) {
        if (!line.startsWith("#")) {
            return false;
        }
        // on passe les #
        int i = 0;
        while (i < line.length() && line.charAt(i) == '#') {
            i++;
        }
        // que des # : ce n'est pas une définition
        if (i == line.length()) {
            return false;
        }
        // après les #, pas de * ni de :
        char next = line.charAt(i);
        if (next == '*' || next == ':') {
            return false;
        }
        return true;
    }
}
