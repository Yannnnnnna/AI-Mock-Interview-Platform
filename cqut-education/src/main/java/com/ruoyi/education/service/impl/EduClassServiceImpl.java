package com.ruoyi.education.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.education.mapper.EduClassMapper;
import com.ruoyi.education.domain.EduClass;
import com.ruoyi.education.service.IEduClassService;

/**
 * 学生管理Service业务层处理
 * 
 * @author solargen
 * @date 2025-06-11
 */
@Service
public class EduClassServiceImpl implements IEduClassService 
{
    @Autowired
    private EduClassMapper eduClassMapper;

    /**
     * 查询学生管理
     * 
     * @param id 学生管理主键
     * @return 学生管理
     */
    @Override
    public EduClass selectEduClassById(Long id)
    {
        return eduClassMapper.selectEduClassById(id);
    }

    /**
     * 查询学生管理列表
     * 
     * @param eduClass 学生管理
     * @return 学生管理
     */
    @Override
    public List<EduClass> selectEduClassList(EduClass eduClass)
    {
        return eduClassMapper.selectEduClassList(eduClass);
    }

    /**
     * 新增学生管理
     * 
     * @param eduClass 学生管理
     * @return 结果
     */
    @Override
    public int insertEduClass(EduClass eduClass)
    {
        eduClass.setCreateTime(DateUtils.getNowDate());
        return eduClassMapper.insertEduClass(eduClass);
    }

    /**
     * 修改学生管理
     * 
     * @param eduClass 学生管理
     * @return 结果
     */
    @Override
    public int updateEduClass(EduClass eduClass)
    {
        eduClass.setUpdateTime(DateUtils.getNowDate());
        return eduClassMapper.updateEduClass(eduClass);
    }

    /**
     * 批量删除学生管理
     * 
     * @param ids 需要删除的学生管理主键
     * @return 结果
     */
    @Override
    public int deleteEduClassByIds(Long[] ids)
    {
        return eduClassMapper.deleteEduClassByIds(ids);
    }

    /**
     * 删除学生管理信息
     * 
     * @param id 学生管理主键
     * @return 结果
     */
    @Override
    public int deleteEduClassById(Long id)
    {
        return eduClassMapper.deleteEduClassById(id);
    }

    /**
     * 查询所有班级列表
     * @return
     */
    @Override
    public List<EduClass> listAll() {
        return eduClassMapper.selectAll();
    }
}
