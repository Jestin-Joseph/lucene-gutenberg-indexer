package org.orhean.indexer;

import java.util.Scanner;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) throws Exception {

        if (args.length < 1) {
            System.out.println("Usage: <thread-count>");
            return;
        }

        int threadCount = Integer.parseInt(args[0]);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.println("1. Index");
            System.out.println("2. Search");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {

                case "1":
                    System.out.print("Enter directory path to index: ");
                    String directoryPath = scanner.nextLine();

                    Indexer indexer = new Indexer("index");

                    indexer.indexDirectory(directoryPath, threadCount);

                    indexer.close();

                    System.out.println("Indexing complete.");
                    break;

                case "2":
                    System.out.print("Enter search term: ");
                    String searchTerm = scanner.nextLine();

                    Searcher searcher = new Searcher();

                    searcher.search(
                            "index",
                            searchTerm);

                    break;

                case "3":
                    System.out.println("Exiting...");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option.");
            }

        }
    }
}
/*
 * mvn exec:java \
 * -Dexec.mainClass="org.orhean.indexer.App" \
 * -Dexec.args="data/sample1.txt"
 */

/*
 * mvn exec:java \
 * -Dexec.mainClass="org.orhean.indexer.App" \
 * -Dexec.args="data/sample1.txt for"
 */