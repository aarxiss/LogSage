package ua.edu.duikt.logsage.analysis;

public record FindingResponse(Long id, String category, String severity, String message,
                              int occurrenceCount, int firstLineNumber, String exampleLineNumbers,
                              String topFrame, String recommendation) {
    public static FindingResponse from(Finding f) {
        return new FindingResponse(f.getId(),f.getCategory(),f.getSeverity(),f.getMessage(),f.getOccurrenceCount(),
                f.getFirstLineNumber(),f.getExampleLineNumbers(),f.getTopFrame(),f.getRecommendation());
    }
}
