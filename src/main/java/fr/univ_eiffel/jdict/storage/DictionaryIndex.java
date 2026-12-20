package fr.univ_eiffel.jdict.storage;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Le fichier d'index : "DICTINDX", puis pour chaque mot le début et la fin de sa ligne.
 */
public class DictionaryIndex implements AutoCloseable {

    // le début de chaque fichier d'index
    public static final String MAGIC = "DICTINDX";

    private static final int HEADER_SIZE = 8;
    private static final int RECORD_SIZE = 8;   // deux nombres de 4 octets par mot

    private String path;
    private RandomAccessFile file;
    private long size;   // nombre de mots dans l'index

    private DictionaryIndex(String path, RandomAccessFile file, long size) {
        this.path = path;
        this.file = file;
        this.size = size;
    }

    /**
     * Trie les mots dans l'ordre de l'index, puis écrit le fichier d'index.
     *
     * @param path le nom du fichier d'index à créer
     * @param entries les mots de l'index
     * @throws IOException si on ne peut pas écrire le fichier
     */
    public static void write(String path, List<IndexEntry> entries) throws IOException {
        Collections.sort(entries);

        try (DataOutputStream output = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(path)))) {
            output.writeBytes(MAGIC);
            for (IndexEntry entry : entries) {
                // writeInt écrit 4 octets (grand-boutiste)
                output.writeInt(entry.start());
                output.writeInt(entry.end());
            }
        }
    }

    /**
     * Ouvre un fichier d'index et vérifie qu'il est correct.
     *
     * @param path le nom du fichier d'index
     * @return l'index ouvert (il faudra le fermer)
     * @throws IOException si le fichier n'existe pas ou n'est pas un index
     */
    public static DictionaryIndex open(String path) throws IOException {
        RandomAccessFile file = new RandomAccessFile(path, "r");
        try {
            long dataLength = file.length() - HEADER_SIZE;
            if (dataLength < 0 || dataLength % RECORD_SIZE != 0) {
                throw new IOException("Fichier d'index invalide : " + path);
            }
            byte[] header = new byte[HEADER_SIZE];
            file.readFully(header);
            if (!new String(header).equals(MAGIC)) {
                throw new IOException("Ce fichier n'est pas un index JDict : " + path);
            }
            return new DictionaryIndex(path, file, dataLength / RECORD_SIZE);
        } catch (IOException e) {
            file.close();
            throw e;
        }
    }

    public long size() {
        return size;
    }

    /**
     * Donne la place de la ligne du mot numéro rank.
     *
     * @param rank le numéro du mot dans l'index (0 pour le premier)
     * @return la place de sa ligne dans le fichier de définitions
     * @throws IOException si on ne peut pas lire le fichier
     */
    public Span spanAt(long rank) throws IOException {
        if (rank < 0 || rank >= size) {
            throw new IndexOutOfBoundsException("Rang hors de l'index : " + rank);
        }
        file.seek(HEADER_SIZE + rank * RECORD_SIZE);
        int start = file.readInt();
        int end = file.readInt();
        if (start < 0 || end < start) {
            throw new IOException("Positions invalides dans l'index au rang " + rank);
        }
        return new Span(start, end);
    }

    /**
     * Lit la place de toutes les lignes, d'un seul coup.
     *
     * @return la place de toutes les lignes
     * @throws IOException si on ne peut pas lire le fichier
     */
    public List<Span> allSpans() throws IOException {
        List<Span> spans = new ArrayList<>();
        try (DataInputStream input = new DataInputStream(new BufferedInputStream(new FileInputStream(path)))) {
            // on saute "DICTINDX"
            input.readFully(new byte[HEADER_SIZE]);
            for (long i = 0; i < size; i++) {
                int start = input.readInt();
                int end = input.readInt();
                spans.add(new Span(start, end));
            }
        }
        return spans;
    }

    @Override
    public void close() throws IOException {
        file.close();
    }
}
