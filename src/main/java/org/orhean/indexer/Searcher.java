package org.orhean.indexer;

import java.nio.file.Path;


import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.FSDirectory;
import org.apache.lucene.search.Query;

public class Searcher {
    public void search(String indexPath, String searchTerm) throws Exception {
        var directory = FSDirectory.open(Path.of(indexPath));
        DirectoryReader reader = DirectoryReader.open(directory);
        System.out.println("Documents in index: " + reader.numDocs());
        var searcher = new IndexSearcher(reader);

        var analyzer = new StandardAnalyzer();
        var parser = new QueryParser("content", analyzer);

        Query query = parser.parse(searchTerm);

        TopDocs results = searcher.search(query, 10);

        System.out.println("Matches found: " + results.totalHits.value());

        for (ScoreDoc scoreDoc : results.scoreDocs) {
            var document = searcher.storedFields().document(scoreDoc.doc);

            System.out.println(
                    document.get("path") +
                            " | score: " +
                            scoreDoc.score);
        }

        reader.close();
        directory.close();

    }
}
