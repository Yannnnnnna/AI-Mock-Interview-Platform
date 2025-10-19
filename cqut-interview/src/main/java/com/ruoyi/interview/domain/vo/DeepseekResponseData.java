package com.ruoyi.interview.domain.vo;

import java.util.List;

/**
 * deepseek生成的问题对应的实体类
 */
public class DeepseekResponseData {

    private List<DeepQuestionVo> questions;

    public List<DeepQuestionVo> getQuestions() {
        return questions;
    }

    public void setQuestions(List<DeepQuestionVo> questions) {
        this.questions = questions;
    }
}
