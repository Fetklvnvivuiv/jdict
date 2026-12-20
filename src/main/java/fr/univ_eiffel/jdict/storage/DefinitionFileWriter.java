package fr.univ_eiffel.jdict.storage;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.univ_eiffel.jdict.TextNormalizer;
import fr.univ_eiffel.jdict.wiktionary.WordEntry;

/**
 * Écrit le fichier de définitions : une ligne JSON par mot.
 */
public class DefinitionFileWriter implements AutoCloseable {

    // format de la date, par exemple 20261014T145610Z
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private BufferedOutputStream output;
    private ObjectMapper json = new ObjectMapper();
    private long position;   // nombre d'octets déjà écrits

    /**
     * Crée le fichier et écrit la première ligne (date et langue).
     *
     * @param path le nom du fichier à créer
     * @param language le code de la langue ("fr" ou "en")
     * @throws IOException si on ne peut pas écrire le fichier
     */
    public DefinitionFileWriter(String path, String language) throws IOException {
        output = new BufferedOutputStream(new FileOutputStream(path));

        Map<String, String> metadata = new LinkedHashMap<>();
        metadata.put(DictionaryMetadata.DESCRIPTION, DictionaryMetadata.DEFINITION_FILE);
        metadata.put(DictionaryMetadata.CREATED_ON, DATE_FORMAT.format(Instant.now()));
        metadata.put(DictionaryMetadata.LANGUAGE, language);

        byte[] firstLine = toBytes(json.writeValueAsString(metadata));
        output.write(firstLine);
        position = firstLine.length;
    }

    /**
     * Ajoute un mot à la fin du fichier et renvoie où se trouve sa ligne.
     *
     * @param entry le mot et ses définitions
     * @return l'entrée d'index du mot
     * @throws IOException si on ne peut pas écrire le fichier
     */
    public IndexEntry write(WordEntry entry) throws IOException {
        byte[] line = toBytes(json.writeValueAsString(entry));
        long end = position + line.length - 1;

        // dans l'index une position fait 4 octets, donc le fichier peut pas dépasser 2 Go
        if (end > Integer.MAX_VALUE) {
            throw new IOException("Le fichier de définitions dépasse 2 Go");
        }

        int startPosition = (int) position;
        int endPosition = (int) end;
        output.write(line);
        position = position + line.length;

        String normalized = TextNormalizer.normalize(entry.title());
        return new IndexEntry(entry.title(), normalized, startPosition, endPosition);
    }

    private static byte[] toBytes(String text) throws IOException {
        String line = text + "\n";
        return line.getBytes("UTF-8");
    }

    @Override
    public void close() throws IOException {
        output.close();
    }
}
