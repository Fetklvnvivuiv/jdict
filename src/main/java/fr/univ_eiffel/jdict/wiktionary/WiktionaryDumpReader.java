package fr.univ_eiffel.jdict.wiktionary;

import java.io.InputStream;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

/**
 * Lit le dump XML du Wiktionary, page par page (avec StAX, sans tout charger).
 */
public class WiktionaryDumpReader implements AutoCloseable {

    private XMLEventReader reader;

    public WiktionaryDumpReader(InputStream input) throws XMLStreamException {
        if (input == null) {
            throw new IllegalArgumentException("Le flux XML ne peut pas être null");
        }
        XMLInputFactory factory = XMLInputFactory.newInstance();

        // pour la sécurité : pas de DTD ni d'entités externes (attaque XXE)
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

        // sans ça Java plante sur les pages très longues (0 = pas de limite)
        factory.setProperty("jdk.xml.maxGeneralEntitySizeLimit", "0");
        factory.setProperty("jdk.xml.totalEntitySizeLimit", "0");
        factory.setProperty("jdk.xml.maxParameterEntitySizeLimit", "0");

        reader = factory.createXMLEventReader(input, "UTF-8");
    }

    /**
     * Lit la page suivante (null s'il n'y en a plus).
     *
     * @return la page suivante, ou null à la fin du fichier
     * @throws XMLStreamException si le XML est mal écrit
     */
    public WikiPage nextPage() throws XMLStreamException {
        String title = "";
        String text = "";
        int namespace = -1;

        while (reader.hasNext()) {
            XMLEvent event = reader.nextEvent();

            if (event.isStartElement()) {
                String tagName = event.asStartElement().getName().getLocalPart();
                if (tagName.equals("title")) {
                    title = reader.getElementText();
                } else if (tagName.equals("ns")) {
                    namespace = Integer.parseInt(reader.getElementText().trim());
                } else if (tagName.equals("text")) {
                    text = reader.getElementText();
                }
            } else if (event.isEndElement()) {
                // fin d'une balise : si c'est </page>, la page est finie
                String tagName = event.asEndElement().getName().getLocalPart();
                if (tagName.equals("page")) {
                    return new WikiPage(title, namespace, text);
                }
            }
        }
        return null;
    }

    @Override
    public void close() throws XMLStreamException {
        reader.close();
    }
}
