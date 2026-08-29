package org.orhean.indexer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

public class Indexer {
    private final IndexWriter writer;

    public Indexer(String indexPath) throws IOException {
        Directory directory = FSDirectory.open(Path.of(indexPath));
        Analyzer analyzer = new StandardAnalyzer();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);

        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE);

        writer = new IndexWriter(directory, config);
    }

    public void indexFile(String filePath) throws IOException {
        String content = FileLoader.readFile(filePath);
        Document document = new Document();

        document.add(new StringField("path", filePath, Field.Store.YES));
        document.add(new TextField("content", content, Field.Store.YES));

        writer.addDocument(document);
        System.out.println("Indexed: " + filePath);

    }

    public void indexDirectory(String directoryPath, int threadCount) throws IOException {

        List<Path> files = FileLoader.findTextFiles(directoryPath);

        System.out.println("Found " + files.size() + " text files.");
        System.out.println("Using " + threadCount + " threads.");
        System.out.println("Found " + files.size() + " text files.");
        long startTime = System.nanoTime();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (Path file : files) {
            executor.submit(() -> {
                try {
                    indexFile(file.toString());
                } catch (IOException e) {
                    System.err.println(
                            "Failed to index: " + file);

                    e.printStackTrace();
                }
            });
        }

        executor.shutdown();

        try {
            executor.awaitTermination(
                    Long.MAX_VALUE,
                    TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "Indexing interrupted",
                    e);
        }

        writer.commit();

        long endTime = System.nanoTime();

        double elapsedSeconds = (endTime - startTime) / 1_000_000_000.0;

        double throughput = files.size() / elapsedSeconds;

        System.out.println();
        System.out.println("----- Indexing Statistics -----");
        System.out.println("Threads: " + threadCount);
        System.out.println("Files indexed: " + files.size());
        System.out.printf(
                "Elapsed time: %.4f seconds%n",
                elapsedSeconds);
        System.out.printf(
                "Throughput: %.2f files/second%n",
                throughput);
        System.out.println("-------------------------------");
    }

    public void close() throws IOException {
        writer.close();
    }
}
