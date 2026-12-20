package fr.univ_eiffel.jdict;

import java.io.IOException;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import fr.univ_eiffel.jdict.storage.DefinitionStore;
import fr.univ_eiffel.jdict.storage.Span;

/**
 * Affiche combien de fois chaque lettre apparaît dans le dictionnaire.
 *
 *   java fr.univ_eiffel.jdict.CharTableMaker definitions > chartable.txt
 *
 * Le résultat peut être donné à grid_build (module L1).
 */
public class CharTableMaker {

    private static final int EXIT_USAGE = 2;
    private static final int EXIT_ERROR = 1;

    /**
     * Compte les lettres de tout le dictionnaire.
     *
     * @param store le dictionnaire à lire
     * @return la table remplie
     * @throws IOException si on ne peut pas lire le dictionnaire
     */
    public CharTable make(DefinitionStore store) throws IOException {
        CharTable table = new CharTable();
        for (Span span : store.spansInFileOrder()) {
            JsonNode entry = store.readEntry(span);

            table.count(entry.path("title").asText());

            for (JsonNode definitionList : entry.path("definitions")) {
                for (JsonNode definition : definitionList) {
                    table.count(definition.asText());
                }
            }
        }
        return table;
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage : java fr.univ_eiffel.jdict.CharTableMaker <nom>");
            System.exit(EXIT_USAGE);
        }
        try (DefinitionStore store = DefinitionStore.open(args[0])) {
            CharTable table = new CharTableMaker().make(store);

            Map<String, Long> frequencies = table.frequencies();
            for (String letter : frequencies.keySet()) {
                IO.println(letter + " " + frequencies.get(letter));
            }
            System.err.println("Digrammes détectés : " + table.digrams());
        } catch (IOException | RuntimeException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(EXIT_ERROR);
        }
    }
}
