public class runXMLParser {
    public static void main(String[] args) {
        SAXParserActors spa = new SAXParserActors();
        spa.runExample();

        SAXParserMains spm = new SAXParserMains();
        spm.runExample();

        SAXParserCasts spc = new SAXParserCasts(spm.getMyFilms(), spa.getMyActors());
        spc.runExample();
    }
}
