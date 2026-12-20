package fr.univ_eiffel.jdict.storage;

/**
 * Un mot de l'index : le mot, sa forme sans accent et la place de sa ligne.
 *
 * @param title le mot
 * @param normalized le mot en majuscules et sans accents
 * @param start la position du premier octet de sa ligne
 * @param end la position du dernier octet de sa ligne
 */
public record IndexEntry(String title, String normalized, int start, int end) implements Comparable<IndexEntry> {

    public IndexEntry {
        if (title == null || normalized == null) {
            throw new IllegalArgumentException("Le mot et sa forme normalisée sont obligatoires");
        }
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("Positions invalides : " + start + "-" + end);
        }
    }

    /**
     * L'ordre de l'index : d'abord sans accent (CONGRES), puis le mot (congres avant congrès).
     *
     * @param other l'autre mot à comparer
     * @return un nombre négatif, nul ou positif selon l'ordre de l'index
     */
    @Override
    public int compareTo(IndexEntry other) {
        int result = normalized.compareTo(other.normalized);
        if (result != 0) {
            return result;
        }
        return title.compareTo(other.title);
    }
}
