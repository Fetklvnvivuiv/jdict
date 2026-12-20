package fr.univ_eiffel;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.xml.stream.XMLStreamException;

import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;

import fr.univ_eiffel.jdict.language.LanguageRules;
import fr.univ_eiffel.jdict.language.Languages;
import fr.univ_eiffel.jdict.storage.DefinitionFileWriter;
import fr.univ_eiffel.jdict.storage.DictionaryFiles;
import fr.univ_eiffel.jdict.storage.DictionaryIndex;
import fr.univ_eiffel.jdict.storage.IndexEntry;
import fr.univ_eiffel.jdict.wiktionary.WikiDefinitionExtractor;
import fr.univ_eiffel.jdict.wiktionary.WikiPage;
import fr.univ_eiffel.jdict.wiktionary.WiktionaryDumpReader;
import fr.univ_eiffel.jdict.wiktionary.WordEntry;

/**
 * Crée le dictionnaire et son index à partir du dump du Wiktionary :
 *
 *   cat frwiktionary.xml.bz2 | java fr.univ_eiffel.DictionaryMaker fr definitions
 */
public class DictionaryMaker {

    // un petit message toutes les 500 000 pages pour voir que ça avance
    private static final int PROGRESS_STEP = 500_000;

    private static final int EXIT_USAGE = 2;
    private static final int EXIT_ERROR = 1;

    private LanguageRules rules;
    private DictionaryFiles files;

    public DictionaryMaker(LanguageRules rules, DictionaryFiles files) {
        if (rules == null || files == null) {
            throw new IllegalArgumentException("Il faut des règles de langue et des fichiers");
        }
        this.rules = rules;
        this.files = files;
    }

    /**
     * Lit le dump, écrit le dictionnaire puis l'index, et renvoie le nombre de mots.
     *
     * @param compressedDump le dump compressé en bzip2
     * @return le nombre de mots gardés
     * @throws IOException si on ne peut pas lire le dump ou écrire les fichiers
     * @throws XMLStreamException si le XML du dump est mal écrit
     */
    public int make(InputStream compressedDump) throws IOException, XMLStreamException {
        WikiDefinitionExtractor extractor = new WikiDefinitionExtractor(rules);
        List<IndexEntry> entries = new ArrayList<>();
        long pageCount = 0;

        try (InputStream xml = new BZip2CompressorInputStream(compressedDump, true);
                WiktionaryDumpReader reader = new WiktionaryDumpReader(xml);
                DefinitionFileWriter writer = new DefinitionFileWriter(files.dictionary(), rules.code())) {

            WikiPage page = reader.nextPage();
            while (page != null) {
                pageCount++;
                if (pageCount % PROGRESS_STEP == 0) {
                    System.err.println(pageCount + " pages lues...");
                }

                // on garde que les mots qui ont des définitions dans notre langue
                if (page.isArticle()) {
                    Map<String, List<String>> definitions = extractor.extract(page.text());
                    if (!definitions.isEmpty()) {
                        WordEntry word = new WordEntry(page.title(), definitions);
                        entries.add(writer.write(word));
                    }
                }

                page = reader.nextPage();
            }
        }

        DictionaryIndex.write(files.index(), entries);
        return entries.size();
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage : cat dump.xml.bz2 | java fr.univ_eiffel.DictionaryMaker "
                    + Languages.codes() + " <nom>");
            System.exit(EXIT_USAGE);
        }
        try {
            LanguageRules rules = Languages.forCode(args[0]);
            DictionaryFiles files = DictionaryFiles.fromBase(args[1]);
            DictionaryMaker maker = new DictionaryMaker(rules, files);
            int count = maker.make(System.in);
            IO.println("Dictionnaire créé : " + count + " mots");
            IO.println("Définitions : " + files.dictionary());
            IO.println("Index : " + files.index());
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(EXIT_USAGE);
        } catch (IOException | XMLStreamException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(EXIT_ERROR);
        }
    }
}
