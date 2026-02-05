package ru.starovoitov.docsservice.dto.response;

public class ApprovalTestDto {

    private AnalysisResult analysis;

    public ApprovalTestDto(AnalysisResult analysis) {
        this.analysis = analysis;
    }

    public AnalysisResult getAnalysis() {
        return analysis;
    }

    public void setAnalysis(AnalysisResult analysis) {
        this.analysis = analysis;
    }
}


