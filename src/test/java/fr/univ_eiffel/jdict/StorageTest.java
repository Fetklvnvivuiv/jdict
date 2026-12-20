package fr.univ_eiffel.jdict;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.univ_eiffel.jdict.storage.DefinitionFileWriter;
import fr.univ_eiffel.jdict.storage.DefinitionStore;
import fr.univ_eiffel.jdict.storage.DictionaryFiles;
import fr.univ_eiffel.jdict.storage.DictionaryIndex;
import fr.univ_eiffel.jdict.storage.IndexEntry;
import fr.univ_eiffel.jdict.storage.Span;
import fr.univ_eiffel.jdict.wiktionary.WordEntry;

/** On écrit un petit dictionnaire de 4 mots, puis on vérifie qu'on le relit bien. */
class StorageTest {

    @TempDir
    Path folder;

    private String createDictionary() throws IOException {
        String base = folder.resolve("test").toString();
        DictionaryFiles files = DictionaryFiles.fromBase(base);
        List<IndexEntry> entries = new ArrayList<>();
        try (DefinitionFileWriter writer = new DefinitionFileWriter(files.dictionary(), "fr")) {
            for (String word : List.of("plage", "congrès", "congres", "Congrès")) {
                entries.add(writer.write(new WordEntry(word, Map.of("nom", List.of("définition de " + word)))));
            }
        }
        DictionaryIndex.write(files.index(), entries);
        return base;
    }

    @Test
    void normalizedSearchReturnsAllFormsInIndexOrder() throws IOException {
        try (DefinitionStore store = DefinitionStore.open(createDictionary())) {
            List<String> results = store.search("CONGRES");
            assertEquals(3, results.size());
            // dans l'index, Congrès (C majuscule) vient avant congres, puis congrès
            assertEquals("Congrès", store.titleOf(results.get(0)));
            assertEquals("congres", store.titleOf(results.get(1)));
            assertEquals("congrès", store.titleOf(results.get(2)));
            assertEquals("fr", store.metadata().language());
        }
    }

    @Test
    void exactSearchReturnsOnlyTheWord() throws IOException {
        try (DefinitionStore store = DefinitionStore.open(createDictionary())) {
            List<String> results = store.search("congres");
            assertEquals(1, results.size());
            assertEquals("congres", store.titleOf(results.get(0)));
            assertTrue(store.search("inconnu").isEmpty());
            assertEquals(1, store.search("plage").size());
        }
    }

    @Test
    void everyEntryCanBeRead() throws IOException {
        try (DefinitionStore store = DefinitionStore.open(createDictionary())) {
            List<String> titles = new ArrayList<>();
            for (Span span : store.spansInFileOrder()) {
                titles.add(store.readEntry(span).path("title").asText());
            }
            assertEquals(4, titles.size());
            assertEquals(4, store.size());
        }
    }
}
