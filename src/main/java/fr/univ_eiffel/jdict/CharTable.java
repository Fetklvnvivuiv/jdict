package fr.univ_eiffel.jdict;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Compte combien de fois chaque lettre de A à Z apparaît.
 * Elle trouve aussi les digrammes : deux lettres presque toujours ensemble, comme QU en français.
 */
public class CharTable {

    // digramme : la lettre est suivie de la même lettre au moins 95 % du temps
    public static final double DIGRAM_RATIO = 0.95;

    // on ignore les lettres trop rares (moins de 1000 fois)
    public static final long DIGRAM_MIN_COUNT = 1000;

    // nombre de lettres de A à Z
    private static final int ALPHABET = 26;

    private double digramRatio;
    private long digramMinCount;

    // letters[0] = nombre de A, letters[1] = nombre de B...
    private long[] letters = new long[ALPHABET];
    // followers[x][y] = combien de fois x est suivie de y
    private long[][] followers = new long[ALPHABET][ALPHABET];

    public CharTable() {
        this(DIGRAM_RATIO, DIGRAM_MIN_COUNT);
    }

    /**
     * Table avec d'autres réglages (pour les tests).
     *
     * @param digramRatio la part à partir de laquelle on garde un digramme (entre 0 et 1)
     * @param digramMinCount le nombre minimum d'apparitions d'une lettre
     */
    public CharTable(double digramRatio, long digramMinCount) {
        if (digramRatio <= 0 || digramRatio > 1 || digramMinCount < 0) {
            throw new IllegalArgumentException("Seuils de digramme invalides");
        }
        this.digramRatio = digramRatio;
        this.digramMinCount = digramMinCount;
    }

    /**
     * Compte les lettres d'un texte (on ne garde que A à Z).
     *
     * @param text un mot ou une définition
     */
    public void count(String text) {
        String normalized = TextNormalizer.normalize(text);
        for (int i = 0; i < normalized.length(); i++) {
            int current = indexOf(normalized.charAt(i));
            if (current == -1) {
                continue;
            }
            letters[current]++;

            // on regarde aussi la lettre d'après, pour les digrammes
            if (i + 1 < normalized.length()) {
                int next = indexOf(normalized.charAt(i + 1));
                if (next != -1) {
                    followers[current][next]++;
                }
            }
        }
    }

    /**
     * Renvoie la liste des digrammes trouvés, par exemple [QU] en français.
     *
     * @return la liste des digrammes
     */
    public List<String> digrams() {
        List<String> digrams = new ArrayList<>();
        for (int x = 0; x < ALPHABET; x++) {
            if (letters[x] == 0 || letters[x] < digramMinCount) {
                continue;
            }

            // la lettre qui suit x le plus souvent
            int best = 0;
            for (int y = 1; y < ALPHABET; y++) {
                if (followers[x][y] > followers[x][best]) {
                    best = y;
                }
            }

            // assez souvent : c'est un digramme
            if (followers[x][best] >= digramRatio * letters[x]) {
                String digram = "" + letterAt(x) + letterAt(best);
                digrams.add(digram);
            }
        }
        return digrams;
    }

    /**
     * Renvoie la table finale, dans l'ordre alphabétique.
     * Un Q de QU ne compte plus comme un Q tout seul.
     *
     * @return chaque lettre (ou digramme) avec son nombre d'apparitions
     */
    public Map<String, Long> frequencies() {
        long[] remaining = new long[ALPHABET];
        for (int x = 0; x < ALPHABET; x++) {
            remaining[x] = letters[x];
        }

        Map<String, Long> table = new TreeMap<>();
        for (String digram : digrams()) {
            int x = indexOf(digram.charAt(0));
            int y = indexOf(digram.charAt(1));
            long pairs = followers[x][y];
            table.put(digram, pairs);
            remaining[x] = remaining[x] - pairs;
            remaining[y] = remaining[y] - pairs;
        }

        for (int x = 0; x < ALPHABET; x++) {
            if (remaining[x] > 0) {
                table.put(String.valueOf(letterAt(x)), remaining[x]);
            }
        }
        return table;
    }

    // numéro d'une lettre : 0 pour A ... 25 pour Z, -1 sinon
    private static int indexOf(char c) {
        if (c >= 'A' && c <= 'Z') {
            return c - 'A';
        }
        return -1;
    }

    private static char letterAt(int index) {
        return (char) ('A' + index);
    }
}
