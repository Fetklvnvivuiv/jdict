package fr.univ_eiffel.jdict;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import com.fasterxml.jackson.databind.JsonNode;

import fr.univ_eiffel.jdict.storage.DefinitionStore;
import fr.univ_eiffel.jdict.storage.Span;

/**
 * Affiche tous les mots en majuscules sans accents, triés, un par ligne :
 *
 *   java fr.univ_eiffel.jdict.NormalizedExtractor definitions > words.txt
 *   java fr.univ_eiffel.jdict.NormalizedExtractor definitions "nom propre,adjectif" > words.txt
 *
 * Le deuxième paramètre permet de garder seulement certains types de mots.
 */
public class NormalizedExtractor {

    private static final int EXIT_USAGE = 2;
    private static final int EXIT_ERROR = 1;

    // les types de mots à garder (vide = tous)
    private List<String> natures;

    public NormalizedExtractor(List<String> natures) {
        if (natures == null) {
            throw new IllegalArgumentException("La liste des natures ne peut pas être null");
        }
        this.natures = natures;
    }

    /**
     * Renvoie tous les mots normalisés (le TreeSet les trie et enlève les doublons).
     *
     * @param store le dictionnaire à lire
     * @return les mots normalisés, triés et sans doublon
     * @throws IOException si on ne peut pas lire le dictionnaire
     */
    public TreeSet<String> extract(DefinitionStore store) throws IOException {
        TreeSet<String> words = new TreeSet<>();
        for (Span span : store.spansInFileOrder()) {
            JsonNode entry = store.readEntry(span);
            if (hasWantedNature(entry.path("definitions"))) {
                String title = entry.path("title").asText();
                words.add(TextNormalizer.normalize(title));
            }
        }
        return words;
    }

    private boolean hasWantedNature(JsonNode definitions) {
        if (natures.isEmpty()) {
            return true;
        }
        for (String nature : natures) {
            if (definitions.has(nature)) {
                return true;
            }
        }
        return false;
    }

    // "nom propre, adjectif" devient [nom propre, adjectif]
    private static List<String> readNatures(String text) {
        List<String> natures = new ArrayList<>();
        String[] parts = text.split(",");
        for (String part : parts) {
            String nature = part.strip();
            if (!nature.isEmpty()) {
                natures.add(nature);
            }
        }
        return natures;
    }

    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Usage : java fr.univ_eiffel.jdict.NormalizedExtractor <nom> [\"nature1,nature2\"]");
            System.exit(EXIT_USAGE);
        }

        List<String> natures = new ArrayList<>();
        if (args.length == 2) {
            natures = readNatures(args[1]);
        }

        try (DefinitionStore store = DefinitionStore.open(args[0])) {
            TreeSet<String> words = new NormalizedExtractor(natures).extract(store);
            for (String word : words) {
                IO.println(word);
            }
            System.err.println("Nombre de mots : " + words.size());
        } catch (IOException | RuntimeException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(EXIT_ERROR);
        }
    }
}
