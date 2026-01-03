package com.example.aiassistant.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * @Author:86134
 * @Date:2026/1/2
 * @Description:
 **/
public class MySimpleVectorStore implements VectorStore {
    private final EmbeddingModel embeddingModel;
    private final List<Document> db = new CopyOnWriteArrayList<>();
    private final List<float[]> embeddings = new CopyOnWriteArrayList<>();

    public MySimpleVectorStore(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public void add(List<Document> documents) {
        for(Document doc:documents){
            float[] embedding = embeddingModel.embed(doc.getContent());
            db.add(doc);
            embeddings.add(embedding);
        }
    }

    @Override
    public Optional<Boolean> delete(List<String> idList) {
        return Optional.of(db.removeIf(doc->idList.contains(doc.getId())));
    }

    @Override
    public List<Document> similaritySearch(SearchRequest request) {
        // 计算查询的向量表示
        float[] queryEmbedding = embeddingModel.embed(request.getQuery());

        // 计算与每个文档的余弦相似度
        List<Document> results = new ArrayList<>();
        for (int i = 0; i < db.size(); i++) {
            float[] docEmbedding = embeddings.get(i);
            float similarity = cosineSimilarity(queryEmbedding, docEmbedding);
            // 将相似度作为元数据存储
            Map<String, Object> metadata = new HashMap<>(db.get(i).getMetadata());
            metadata.put("similarity", similarity);
            Document docWithScore = new Document(db.get(i).getId(), db.get(i).getContent(), metadata);
            results.add(docWithScore);
        }

        // 按相似度降序排序并返回topK结果
        return results.stream()
                .sorted((a, b) -> Float.compare(
                    (Float) b.getMetadata().get("similarity"), 
                    (Float) a.getMetadata().get("similarity")))
                .limit(request.getTopK())
                .collect(Collectors.toList());
    }

    /**
     * 计算两个向量的余弦相似度
     */
    private float cosineSimilarity(float[] vectorA, float[] vectorB) {
        float dotProduct = 0.0f;
        float normA = 0.0f;
        float normB = 0.0f;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }

        if (normA == 0 || normB == 0) {
            return 0;
        }

        return (float) (dotProduct / (Math.sqrt(normA) * Math.sqrt(normB)));
    }
}
