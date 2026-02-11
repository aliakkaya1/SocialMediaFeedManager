import java.io.*;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java Main <input_file> <output_file>");
            return;
        }

        String inputFile = args[0];
        String outputFile = args[1];

        FeedManager feedManager = new FeedManager();

        try {
            feedManager.processFile(inputFile, outputFile);
            // Output message is optional as per project requirements
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
