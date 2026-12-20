package fr.univ_eiffel.jdict.storage;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.univ_eiffel.jdict.TextNormalizer;

/**
 * Un dictionnaire ouvert, prêt à être lu (le fichier .dict et son index).
 */
public class DefinitionStore implements AutoCloseable {

    private RandomAccessFile dictionary;
    private DictionaryIndex index;
    private DictionaryMetadata metadata;
    private ObjectMapper json = new ObjectMapper();

    private DefinitionStore(RandomAccessFile dictionary, DictionaryIndex index, DictionaryMetadata metadata) {
        this.dictionary = dictionary;
        this.index = index;
        this.metadata = metadata;
    }

    /**
     * Ouvre le dictionnaire : "definitions" ouvre definitions.dict et definitions.index.
     *
     * @param base le nom du dictionnaire, par exemple "definitions"
     * @return le dictionnaire ouvert (il faudra le fermer)
     * @throws IOException si un fichier manque ou n'est pas correct
     */
    public static DefinitionStore open(String base) throws IOException {
        DictionaryFiles files = DictionaryFiles.fromBase(base);
        RandomAccessFile dictionary = new RandomAccessFile(files.dictionary(), "r");
        try {
            DictionaryMetadata metadata = readMetadata(dictionary);
            DictionaryIndex index = DictionaryIndex.open(files.index());
            return new DefinitionStore(dictionary, index, metadata);
        } catch (IOException | RuntimeException e) {
            dictionary.close();
            throw e;
        }
    }

    private static DictionaryMetadata readMetadata(RandomAccessFile dictionary) throws IOException {
        String firstLine = dictionary.readLine();
        if (firstLine == null) {
            throw new IOException("Le fichier de définitions est vide");
        }
        JsonNode header = new ObjectMapper().readTree(firstLine);
        String description = header.path(DictionaryMetadata.DESCRIPTION).asText();
        if (!description.equals(DictionaryMetadata.DEFINITION_FILE)) {
            throw new IOException("Ce fichier n'est pas un fichier de définitions JDict");
        }
        String createdOn = header.path(DictionaryMetadata.CREATED_ON).asText();
        String language = header.path(DictionaryMetadata.LANGUAGE).asText();
        return new DictionaryMetadata(createdOn, language);
    }

    public DictionaryMetadata metadata() {
        return metadata;
    }

    public long size() {
        return index.size();
    }

    /**
     * Cherche un mot et renvoie ses lignes JSON.
     * Si le mot est en majuscules (CONGRES), on renvoie aussi Congrès, congres et congrès.
     *
     * @param word le mot cherché
     * @return les lignes JSON trouvées (liste vide si rien)
     * @throws IOException si on ne peut pas lire le fichier
     */
    public List<String> search(String word) throws IOException {
        boolean allForms = word.equals(word.toUpperCase());
        String key = TextNormalizer.normalize(word);
        List<String> results = new ArrayList<>();

        // dichotomie : on regarde le mot du milieu et on garde la bonne moitié
        long low = 0;
        long high = index.size();
        while (low < high) {
            long middle = (low + high) / 2;
            String middleTitle = titleOf(entryAt(middle));
            String middleKey = TextNormalizer.normalize(middleTitle);
            if (middleKey.compareTo(key) < 0) {
                // trop petit : on va à droite
                low = middle + 1;
            } else {
                // sinon on va à gauche
                high = middle;
            }
        }

        // les mots qui s'écrivent pareil sans accent sont collés dans l'index, on les prend tous
        long rank = low;
        while (rank < index.size()) {
            String entry = entryAt(rank);
            String title = titleOf(entry);
            if (!TextNormalizer.normalize(title).equals(key)) {
                break;
            }
            if (allForms || title.equals(word)) {
                results.add(entry);
            }
            rank++;
        }
        return results;
    }

    /**
     * La place de toutes les lignes, dans l'ordre du fichier.
     *
     * @return la place de toutes les lignes, dans l'ordre du fichier
     * @throws IOException si on ne peut pas lire l'index
     */
    public List<Span> spansInFileOrder() throws IOException {
        List<Span> spans = index.allSpans();
        Collections.sort(spans);
        return spans;
    }

    /**
     * Lit une ligne et la transforme en JSON.
     *
     * @param span la place de la ligne dans le fichier
     * @return la ligne sous forme d'objet JSON
     * @throws IOException si on ne peut pas lire le fichier
     */
    public JsonNode readEntry(Span span) throws IOException {
        return json.readTree(read(span));
    }

    /**
     * Le mot d'une ligne JSON (le champ "title").
     *
     * @param entry une ligne JSON du dictionnaire
     * @return le mot de cette ligne
     * @throws IOException si la ligne n'est pas du JSON correct
     */
    public String titleOf(String entry) throws IOException {
        return json.readTree(entry).path("title").asText();
    }

    /**
     * La ligne JSON du mot numéro rank dans l'index.
     *
     * @param rank le numéro du mot dans l'index (0 pour le premier)
     * @return la ligne JSON de ce mot
     * @throws IOException si on ne peut pas lire le fichier
     */
    public String entryAt(long rank) throws IOException {
        Span span = index.spanAt(rank);
        return read(span);
    }

    private String read(Span span) throws IOException {
        if (span.end() >= dictionary.length()) {
            throw new IOException("L'index ne correspond pas au fichier de définitions");
        }
        byte[] bytes = new byte[span.length()];
        dictionary.seek(span.start());
        dictionary.readFully(bytes);
        // on enlève le retour à la ligne
        String line = new String(bytes, "UTF-8");
        return line.strip();
    }

    @Override
    public void close() throws IOException {
        index.close();
        dictionary.close();
    }
}
