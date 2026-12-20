package fr.univ_eiffel.jdict;

import java.io.IOException;
import java.io.PrintStream;
import java.util.Scanner;

import fr.univ_eiffel.jdict.storage.DefinitionStore;

/**
 * Mode interactif : on ouvre le dictionnaire une fois, puis on cherche autant de mots qu'on veut.
 *
 *   java fr.univ_eiffel.jdict.InteractiveUI definitions
 */
public class InteractiveUI {

    private static final String PROMPT = "jdict> ";
    private static final String DEFAULT_BASE = "definitions";
    private static final int EXIT_ERROR = 1;

    private DefinitionStore store;
    private DictionarySearcher searcher;
    private PrintStream output;

    public InteractiveUI(DefinitionStore store, PrintStream output) {
        if (store == null || output == null) {
            throw new IllegalArgumentException("Il faut un dictionnaire ouvert et une sortie");
        }
        this.store = store;
        this.searcher = new DictionarySearcher(store);
        this.output = output;
    }

    /**
     * Lit les commandes une par une, jusqu'à "quitter" ou Ctrl+D.
     *
     * @param input ce que tape l'utilisateur
     * @throws IOException si on ne peut pas lire le dictionnaire
     */
    public void run(Scanner input) throws IOException {
        output.println("JDict : dictionnaire « " + store.metadata().language() + " », "
                + store.size() + " mots. Tapez « aide » pour la liste des commandes.");
        output.print(PROMPT);
        output.flush();

        while (input.hasNextLine()) {
            String command = input.nextLine().strip();
            if (command.equals("quitter") || command.equals("exit")) {
                break;
            }
            execute(command);
            output.print(PROMPT);
            output.flush();
        }
        output.println("Au revoir !");
    }

    private void execute(String command) throws IOException {
        if (command.isEmpty()) {
            return;
        }
        if (command.equals("aide") || command.equals("help")) {
            showHelp();
            return;
        }
        if (command.equals("info")) {
            showInfo();
            return;
        }
        int count = searcher.printResults(command, output);
        if (count == 0) {
            output.println("Aucun résultat pour : " + command);
        }
    }

    private void showHelp() {
        output.println("  mot            définitions exactes du mot (ex. congrès)");
        output.println("  MOT            toutes les formes de ce mot normalisé (ex. CONGRES)");
        output.println("  yaml:MOT       même chose, affiché en YAML");
        output.println("  info           informations sur le dictionnaire");
        output.println("  aide           cette aide");
        output.println("  quitter        fin de la session (ou Ctrl+D)");
    }

    private void showInfo() {
        output.println("  langue      : " + store.metadata().language());
        output.println("  créé le     : " + store.metadata().createdOn());
        output.println("  mots        : " + store.size());
    }

    public static void main(String[] args) {
        String base = DEFAULT_BASE;
        if (args.length > 0) {
            base = args[0];
        }
        try (DefinitionStore store = DefinitionStore.open(base)) {
            Scanner input = new Scanner(System.in, "UTF-8");
            InteractiveUI ui = new InteractiveUI(store, System.out);
            ui.run(input);
        } catch (IOException | RuntimeException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(EXIT_ERROR);
        }
    }
}
