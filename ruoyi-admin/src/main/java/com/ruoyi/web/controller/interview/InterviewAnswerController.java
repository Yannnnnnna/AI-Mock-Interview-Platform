package com.ruoyi.web.controller.interview;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.HuaWeiSISUtils;
import com.ruoyi.common.utils.QiNiuUtils;
import com.ruoyi.interview.domain.InterviewAnswer;
import com.ruoyi.interview.service.IInterviewAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Map;

/**
 * 面试回答控制器
 */
@RestController
@RequestMapping("/interview/answer")
public class InterviewAnswerController {

    @Autowired
    private IInterviewAnswerService interviewAnswerService;

    /**
     * 提交面试录音
     * @param file 上传的文件
     * @param questionId 录音文件对应的问题
     * @return
     */
    @PostMapping("/handleAnswer")
    public AjaxResult handleAnswer(MultipartFile file,Long questionId) throws IOException {
        // 1、接收上传的文件
        // 文件名  answer_{questionId}.扩展名
        String filename = file.getOriginalFilename();
        // 文件名的处理
        // 上传到七牛云，并获取七牛云返回的文件数据
        QiNiuUtils.upload(file.getInputStream(),filename);

        // 把信息存储到mysql中
        InterviewAnswer answer = new InterviewAnswer();
        answer.setQuestionId(questionId);
        final String fileUrl = Constants.QINIU_URL_PREFIX + filename;
        answer.setAudioUrl(fileUrl);
        interviewAnswerService.insertInterviewAnswer(answer);
        // 获取answer的数据库的id
        final long answerId = answer.getId();

        // 4、调用华为云SIS进行录音转文本
        // 异步的形式
        new Thread(() -> {
            String jobId = HuaWeiSISUtils.doSubmit(fileUrl);
            Map<String,Object> map = HuaWeiSISUtils.getResult(jobId);
            // 修改这个answer的content和duration
            InterviewAnswer interviewAnswer = interviewAnswerService.selectInterviewAnswerById(answerId);
            Integer audioDuration = (Integer) map.get("audioDuration");
            interviewAnswer.setDuration(audioDuration.longValue());
            interviewAnswer.setContent((String)map.get("text"));
            interviewAnswerService.updateInterviewAnswer(interviewAnswer);
        }).start();


        return AjaxResult.success();
    }

    /**
     * 测试微信小程序录音单文件上传
     * @param file
     * @param questionId
     * @return
     * @throws IOException
     */
    @PostMapping("/testUploadRecord")
    public AjaxResult testUploadRecord(MultipartFile file,Long questionId) throws IOException {
        System.out.println("questionId:"+questionId);
        String filename = file.getOriginalFilename();
        File target = new File("D:/files/"+filename);
        OutputStream outputStream = new FileOutputStream(target);
        InputStream inputStream = file.getInputStream();

        byte[] bytes = new byte[1024];
        int len;
        while ((len = inputStream.read(bytes)) != -1) {
            outputStream.write(bytes, 0, len);
        }

        outputStream.flush();
        outputStream.close();

        return AjaxResult.success();

    }

}
