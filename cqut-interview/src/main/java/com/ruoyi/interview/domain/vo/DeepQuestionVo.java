package com.ruoyi.interview.domain.vo;

public class DeepQuestionVo {

    private String dimension;
    private String type;
    private String language;
    private String text;
    private String difficulty;
    private String sample_answer;

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getSample_answer() {
        return sample_answer;
    }

    public void setSample_answer(String sample_answer) {
        this.sample_answer = sample_answer;
    }
}
