package com.ruoyi.education.service.impl;

import java.beans.Transient;
import java.util.Arrays;
import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.education.mapper.EduClassMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.education.mapper.EduStudentMapper;
import com.ruoyi.education.domain.EduStudent;
import com.ruoyi.education.service.IEduStudentService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 学生管理Service业务层处理
 * 
 * @author solargen
 * @date 2025-06-11
 */
@Service
public class EduStudentServiceImpl implements IEduStudentService 
{
    @Autowired
    private EduStudentMapper eduStudentMapper;
    @Autowired
    private EduClassMapper eduClassMapper;

    /**
     * 查询学生管理
     * 
     * @param id 学生管理主键
     * @return 学生管理
     */
    @Override
    public EduStudent selectEduStudentById(Long id)
    {
        return eduStudentMapper.selectEduStudentById(id);
    }

    /**
     * 查询学生管理列表
     * 
     * @param eduStudent 学生管理
     * @return 学生管理
     */
    @Override
    public List<EduStudent> selectEduStudentList(EduStudent eduStudent)
    {
        return eduStudentMapper.selectEduStudentList(eduStudent);
    }

    /**
     * 新增学生管理
     * 
     * @param eduStudent 学生管理
     * @return 结果
     */
    @Override
    public int insertEduStudent(EduStudent eduStudent)
    {
        // 设置创建时间
        eduStudent.setCreateTime(DateUtils.getNowDate());
        // 通过mapper的insertEduStudent进行插入
        eduStudentMapper.insertEduStudent(eduStudent);
        // 更改班级人数
        return eduClassMapper.incrementStudentCount(eduStudent.getClassId());
    }

    /**
     * 修改学生管理
     * 
     * @param eduStudent 学生管理
     * @return 结果
     */
    @Override
    @Transactional
    public int updateEduStudent(EduStudent eduStudent)
    {
        // 查询该学生之前的班级信息
        Long classId = eduStudentMapper.selectEduStudentById(eduStudent.getId()).getClassId();
        // 和新班级对比
        if(classId != eduStudent.getClassId()){
            // 修改班级人数,原班级-1，新班级+1
            eduClassMapper.decrementStudentCount(classId);
            eduClassMapper.incrementStudentCount(eduStudent.getClassId());
        }
        eduStudent.setUpdateTime(DateUtils.getNowDate());
        return eduStudentMapper.updateEduStudent(eduStudent);
    }

    /**
     * 批量删除学生管理
     * 
     * @param ids 需要删除的学生管理主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteEduStudentByIds(Long[] ids)
    {
        // 修改学生的班级人数
        Arrays.stream(ids).forEach(id->{
            // id是学生的id，根据学生id查询学生的班级id
            Long classId = eduStudentMapper.selectEduStudentById(id).getClassId();
            eduClassMapper.decrementStudentCount(classId);
        });
        // 删除
        eduStudentMapper.deleteEduStudentByIds(ids);
        return 1;
    }


    /**
     * 删除学生管理信息
     * 
     * @param id 学生管理主键
     * @return 结果
     */
    @Override
    public int deleteEduStudentById(Long id)
    {
        return eduStudentMapper.deleteEduStudentById(id);
    }
}
