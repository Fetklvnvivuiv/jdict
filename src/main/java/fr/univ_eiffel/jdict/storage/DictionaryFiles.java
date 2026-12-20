package fr.univ_eiffel.jdict.storage;

/**
 * Les deux fichiers d'un dictionnaire.
 * Avec le nom "definitions", on obtient definitions.dict et definitions.index.
 *
 * @param dictionary le nom du fichier de définitions (.dict)
 * @param index le nom du fichier d'index (.index)
 */
public record DictionaryFiles(String dictionary, String index) {

    public DictionaryFiles {
        if (dictionary == null || index == null) {
            throw new IllegalArgumentException("Les deux fichiers doivent être indiqués");
        }
    }

    /**
     * Donne les deux noms de fichiers.
     *
     * @param base le nom du dictionnaire, par exemple "definitions"
     * @return les deux noms de fichiers
     */
    public static DictionaryFiles fromBase(String base) {
        if (base.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom de dictionnaire vide");
        }
        return new DictionaryFiles(base + ".dict", base + ".index");
    }
}
