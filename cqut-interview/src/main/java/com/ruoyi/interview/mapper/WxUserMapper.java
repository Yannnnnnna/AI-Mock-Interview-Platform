package com.ruoyi.interview.mapper;

import java.util.List;
import com.ruoyi.common.core.domain.entity.WxUser;
import org.apache.ibatis.annotations.Param;

/**
 * 小程序用户Mapper接口
 *
 * @author solargen
 * @date 2025-06-11
 */
public interface WxUserMapper
{
    /**
     * 查询小程序用户
     *
     * @param id 小程序用户主键
     * @return 小程序用户
     */
    public WxUser selectWxUserById(Long id);

    /**
     * 查询小程序用户列表
     *
     * @param wxUser 小程序用户
     * @return 小程序用户集合
     */
    public List<WxUser> selectWxUserList(WxUser wxUser);

    /**
     * 新增小程序用户
     *
     * @param wxUser 小程序用户
     * @return 结果
     */
    public int insertWxUser(WxUser wxUser);

    /**
     * 修改小程序用户
     *
     * @param wxUser 小程序用户
     * @return 结果
     */
    public int updateWxUser(WxUser wxUser);

    /**
     * 删除小程序用户
     *
     * @param id 小程序用户主键
     * @return 结果
     */
    public int deleteWxUserById(Long id);

    /**
     * 批量删除小程序用户
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxUserByIds(Long[] ids);

    /**
     * 修改用户状态
     * @param id
     * @param status
     * @return
     */
    int updateStatusById(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 根据openid查询微信用户信息
     * @param openid
     * @return
     */
    WxUser selectByOpenid(String openid);
}
