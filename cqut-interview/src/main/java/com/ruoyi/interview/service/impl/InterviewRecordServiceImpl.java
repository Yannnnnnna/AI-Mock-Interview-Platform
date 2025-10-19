package com.ruoyi.interview.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.interview.domain.InterviewQuestion;
import com.ruoyi.interview.domain.vo.DeepQuestionVo;
import com.ruoyi.interview.domain.vo.DeepseekResponseData;
import com.ruoyi.interview.mapper.InterviewQuestionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.interview.mapper.InterviewRecordMapper;
import com.ruoyi.interview.domain.InterviewRecord;
import com.ruoyi.interview.service.IInterviewRecordService;

/**
 * 模拟面试记录Service业务层处理
 * 
 * @author lishugen
 * @date 2025-06-12
 */
@Service
public class InterviewRecordServiceImpl implements IInterviewRecordService 
{
    @Autowired
    private InterviewRecordMapper interviewRecordMapper;
    @Autowired
    private InterviewQuestionMapper interviewQuestionMapper;

    /**
     * 查询模拟面试记录
     * 
     * @param id 模拟面试记录主键
     * @return 模拟面试记录
     */
    @Override
    public InterviewRecord selectInterviewRecordById(Long id)
    {
        return interviewRecordMapper.selectInterviewRecordById(id);
    }

    /**
     * 查询模拟面试记录列表
     * 
     * @param interviewRecord 模拟面试记录
     * @return 模拟面试记录
     */
    @Override
    public List<InterviewRecord> selectInterviewRecordList(InterviewRecord interviewRecord)
    {
        return interviewRecordMapper.selectInterviewRecordList(interviewRecord);
    }

    /**
     * 新增模拟面试记录
     * 
     * @param interviewRecord 模拟面试记录
     * @return 结果
     */
    @Override
    public int insertInterviewRecord(InterviewRecord interviewRecord)
    {
        interviewRecord.setCreateTime(DateUtils.getNowDate());
        return interviewRecordMapper.insertInterviewRecord(interviewRecord);
    }

    /**
     * 修改模拟面试记录
     * 
     * @param interviewRecord 模拟面试记录
     * @return 结果
     */
    @Override
    public int updateInterviewRecord(InterviewRecord interviewRecord)
    {
        interviewRecord.setUpdateTime(DateUtils.getNowDate());
        return interviewRecordMapper.updateInterviewRecord(interviewRecord);
    }

    /**
     * 批量删除模拟面试记录
     * 
     * @param ids 需要删除的模拟面试记录主键
     * @return 结果
     */
    @Override
    public int deleteInterviewRecordByIds(Long[] ids)
    {
        return interviewRecordMapper.deleteInterviewRecordByIds(ids);
    }

    /**
     * 删除模拟面试记录信息
     * 
     * @param id 模拟面试记录主键
     * @return 结果
     */
    @Override
    public int deleteInterviewRecordById(Long id)
    {
        return interviewRecordMapper.deleteInterviewRecordById(id);
    }
    /**
     * 解析ds返回的问题，添加一次面试记录
     * @param positionId 岗位ID
     * @param message
     * @return 面试记录ID
     */
    @Override
    public Long generateRecord(Long positionId,String message) {
        // 1、添加面试记录，拿到新添加的面试记录的ID
        // 1.1 获取到当前登录的微信用户ID
        Long wxUserId = SecurityUtils.getLoginUser().getUserId();
        // 1.2 创建并存储面试记录
        InterviewRecord record = new InterviewRecord();
        record.setUserId(wxUserId);
        record.setPositionId(positionId);
        interviewRecordMapper.insertInterviewRecord(record);
        // 2、添加问题
        DeepseekResponseData data = JSONObject.parseObject(message,DeepseekResponseData.class);
        List<DeepQuestionVo> questions = data.getQuestions();
        List<InterviewQuestion> interviewQuestions = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            DeepQuestionVo question = questions.get(i);
            InterviewQuestion interviewQuestion = new InterviewQuestion();
            interviewQuestion.setRecordId(record.getId());
            interviewQuestion.setQuestionNo((long)i);
            interviewQuestion.setContent(question.getText());
            interviewQuestion.setQuestionPrompt(question.getSample_answer());
            interviewQuestion.setCreateTime(new Date());
            interviewQuestions.add(interviewQuestion);
        }
        interviewQuestionMapper.insertInterviewQuestionBatch(interviewQuestions);
        // 3、返回面试记录ID
        return record.getId();

    }

    /**
     * 开始面试
     * @param recordId
     * @return
     */
    @Override
    public List<InterviewQuestion> start(Long recordId) {
        // 1、修改面试记录状态
        InterviewRecord record = interviewRecordMapper.selectInterviewRecordById(recordId);
        record.setStartTime(new Date());
        record.setStatus("0");
        interviewRecordMapper.updateInterviewRecord(record);
        // 2、查询面试题目
        InterviewQuestion query = new InterviewQuestion();
        query.setRecordId(record.getId());
        List<InterviewQuestion> interviewQuestions = interviewQuestionMapper.selectInterviewQuestionList(query);
        return interviewQuestions;
    }
}
