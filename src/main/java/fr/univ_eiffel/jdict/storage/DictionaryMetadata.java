package fr.univ_eiffel.jdict.storage;

/**
 * La première ligne du fichier de définitions, par exemple :
 * {"description":"definition file","created_on":"20261014T145610Z","language":"fr"}
 *
 * @param createdOn la date de création du fichier
 * @param language le code de la langue
 */
public record DictionaryMetadata(String createdOn, String language) {

    // les noms des champs dans le JSON
    public static final String DESCRIPTION = "description";
    public static final String DEFINITION_FILE = "definition file";
    public static final String CREATED_ON = "created_on";
    public static final String LANGUAGE = "language";

    public DictionaryMetadata {
        if (language == null) {
            throw new IllegalArgumentException("La langue du dictionnaire doit être connue");
        }
    }
}
