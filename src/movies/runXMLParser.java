package movies;

public class runXMLParser {
    public static void main(String[] args) {
        SAXParserActors spa = new SAXParserActors();
        SAXParserMains spm = new SAXParserMains();

        Thread actorsThread = new Thread(() -> spa.runExample());
        Thread mainsThread = new Thread(() -> spm.runExample());

        actorsThread.start();
        mainsThread.start();

        try {
            actorsThread.join();
            mainsThread.join();
        } catch (InterruptedException ie) {
            ie.printStackTrace();
        }

        SAXParserCasts spc = new SAXParserCasts(spm.getMyFilms(), spa.getMyActors());
        spc.runExample();
    }
}
