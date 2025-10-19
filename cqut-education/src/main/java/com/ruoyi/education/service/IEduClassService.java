package com.ruoyi.education.service;

import java.util.List;
import com.ruoyi.education.domain.EduClass;

/**
 * 学生管理Service接口
 * 
 * @author solargen
 * @date 2025-06-11
 */
public interface IEduClassService 
{
    /**
     * 查询学生管理
     * 
     * @param id 学生管理主键
     * @return 学生管理
     */
    public EduClass selectEduClassById(Long id);

    /**
     * 查询学生管理列表
     * 
     * @param eduClass 学生管理
     * @return 学生管理集合
     */
    public List<EduClass> selectEduClassList(EduClass eduClass);

    /**
     * 新增学生管理
     * 
     * @param eduClass 学生管理
     * @return 结果
     */
    public int insertEduClass(EduClass eduClass);

    /**
     * 修改学生管理
     * 
     * @param eduClass 学生管理
     * @return 结果
     */
    public int updateEduClass(EduClass eduClass);

    /**
     * 批量删除学生管理
     * 
     * @param ids 需要删除的学生管理主键集合
     * @return 结果
     */
    public int deleteEduClassByIds(Long[] ids);

    /**
     * 删除学生管理信息
     * 
     * @param id 学生管理主键
     * @return 结果
     */
    public int deleteEduClassById(Long id);

    /**
     * 列表所有班级信息
     * @return
     */
    List<EduClass> listAll();
}
