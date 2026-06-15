package com.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "rag")
public class RagProperties {

    private final Retrieval retrieval = new Retrieval();
    private final Memory memory = new Memory();

    public Retrieval getRetrieval() { return retrieval; }
    public Memory getMemory() { return memory; }

    public static class Retrieval {
        private int topK = 5;
        private int maxSegmentSize = 500;
        private int segmentOverlap = 50;

        public int getTopK() { return topK; }
        public void setTopK(int topK) { this.topK = topK; }
        public int getMaxSegmentSize() { return maxSegmentSize; }
        public void setMaxSegmentSize(int maxSegmentSize) { this.maxSegmentSize = maxSegmentSize; }
        public int getSegmentOverlap() { return segmentOverlap; }
        public void setSegmentOverlap(int segmentOverlap) { this.segmentOverlap = segmentOverlap; }
    }

    public static class Memory {
        private int maxMessages = 10;

        public int getMaxMessages() { return maxMessages; }
        public void setMaxMessages(int maxMessages) { this.maxMessages = maxMessages; }
    }
}
