package fr.univ_eiffel.jdict;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;

import fr.univ_eiffel.jdict.storage.DefinitionStore;

/**
 * Cherche les définitions d'un mot.
 *
 *   java fr.univ_eiffel.jdict.DictionarySearcher definitions congres
 *   java fr.univ_eiffel.jdict.DictionarySearcher definitions CONGRES
 *   java fr.univ_eiffel.jdict.DictionarySearcher definitions yaml:CONGRES
 *
 * Sans mot, il lit les mots un par un et répond sur une ligne (pour javanetworkize).
 */
public class DictionarySearcher {

    private static final int EXIT_NOT_FOUND = 1;
    private static final int EXIT_USAGE = 2;
    private static final int EXIT_ERROR = 3;

    // "yaml:" devant le mot = résultat en YAML
    private static final String YAML_PREFIX = "yaml:";

    private DefinitionStore store;
    private ObjectMapper jsonMapper = new ObjectMapper();
    private YAMLMapper yamlMapper = new YAMLMapper();

    public DictionarySearcher(DefinitionStore store) {
        if (store == null) {
            throw new IllegalArgumentException("Il faut un dictionnaire ouvert");
        }
        this.store = store;
    }

    /**
     * Affiche les résultats d'une recherche et renvoie combien on en a trouvé.
     *
     * @param request la requête tapée
     * @param output l'endroit où afficher les résultats
     * @return le nombre de résultats
     * @throws IOException si on ne peut pas lire le dictionnaire
     */
    public int printResults(String request, PrintStream output) throws IOException {
        String word = request.strip();
        boolean yaml = false;
        if (word.startsWith(YAML_PREFIX)) {
            yaml = true;
            word = word.substring(YAML_PREFIX.length()).strip();
        }

        List<String> entries = store.search(word);
        for (String entry : entries) {
            if (yaml) {
                output.println(toYaml(entry));
            } else {
                output.println(entry);
            }
        }
        return entries.size();
    }

    private String toYaml(String entry) throws IOException {
        JsonNode tree = jsonMapper.readTree(entry);
        String text = yamlMapper.writeValueAsString(tree);
        return text.strip();
    }

    /**
     * Répond sur une seule ligne, par exemple [{"title":"plage",...}] ou [] si rien.
     *
     * @param word le mot cherché
     * @return un tableau JSON sur une seule ligne
     * @throws IOException si on ne peut pas lire le dictionnaire
     */
    public String answerOnOneLine(String word) throws IOException {
        List<String> entries = store.search(word.strip());
        StringBuilder answer = new StringBuilder("[");
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                answer.append(",");
            }
            answer.append(entries.get(i));
        }
        answer.append("]");
        return answer.toString();
    }

    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Usage : java fr.univ_eiffel.jdict.DictionarySearcher <nom> [mot|yaml:mot]");
            System.exit(EXIT_USAGE);
        }
        try (DefinitionStore store = DefinitionStore.open(args[0])) {
            DictionarySearcher searcher = new DictionarySearcher(store);

            if (args.length == 2) {
                int count = searcher.printResults(args[1], System.out);
                if (count == 0) {
                    System.err.println("Aucun résultat pour : " + args[1]);
                    System.exit(EXIT_NOT_FOUND);
                }
                return;
            }

            // pas de mot donné : on lit les mots un par un (c'est ce que veut javanetworkize)
            Scanner input = new Scanner(System.in, "UTF-8");
            while (input.hasNextLine()) {
                String line = input.nextLine();
                if (!line.trim().isEmpty()) {
                    IO.println(searcher.answerOnOneLine(line));
                    System.out.flush();
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(EXIT_ERROR);
        }
    }
}
