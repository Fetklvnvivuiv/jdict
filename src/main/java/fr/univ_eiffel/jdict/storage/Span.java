package fr.univ_eiffel.jdict.storage;

/**
 * La place d'une ligne dans le fichier : son premier et son dernier octet.
 *
 * @param start la position du premier octet
 * @param end la position du dernier octet
 */
public record Span(int start, int end) implements Comparable<Span> {

    public int length() {
        return end - start + 1;
    }

    /**
     * Range les lignes dans l'ordre du fichier.
     *
     * @param other l'autre ligne à comparer
     * @return un nombre négatif, nul ou positif selon l'ordre dans le fichier
     */
    @Override
    public int compareTo(Span other) {
        return Integer.compare(start, other.start);
    }
}
