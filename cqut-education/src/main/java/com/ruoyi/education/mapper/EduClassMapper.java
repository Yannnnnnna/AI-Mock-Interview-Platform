package com.ruoyi.education.mapper;

import java.util.List;
import com.ruoyi.education.domain.EduClass;

/**
 * 学生管理Mapper接口
 * 
 * @author solargen
 * @date 2025-06-11
 */
public interface EduClassMapper 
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
     * 删除学生管理
     * 
     * @param id 学生管理主键
     * @return 结果
     */
    public int deleteEduClassById(Long id);

    /**
     * 批量删除学生管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEduClassByIds(Long[] ids);

    /**
     * 查询所有班级信息
     * @return
     */
    List<EduClass> selectAll();

    /**
     * 增加班级人数
     * @param classId
     * @return
     */
    int incrementStudentCount(Long classId);

    /**
     * 减少班级人数
     * @param classId
     */
    void decrementStudentCount(Long classId);
}
