package fr.univ_eiffel.jdict.wiktionary;

/**
 * Une page du dump : son titre, son espace de noms (0 pour un vrai article) et son texte.
 *
 * @param title le titre de la page (le mot)
 * @param namespace le numéro d'espace de noms (0 pour un article)
 * @param text le texte de la page, au format du wiki
 */
public record WikiPage(String title, int namespace, String text) {

    // numéro d'espace de noms des articles
    public static final int ARTICLE_NAMESPACE = 0;

    public WikiPage {
        if (title == null || text == null) {
            throw new IllegalArgumentException("Une page doit avoir un titre et un texte");
        }
    }

    public boolean isArticle() {
        if (namespace != ARTICLE_NAMESPACE) {
            return false;
        }
        return !title.trim().isEmpty();
    }
}
