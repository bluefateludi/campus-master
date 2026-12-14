package com.copyctrl.mapper;

import com.copyctrl.model.CampAdmin;
import com.copyctrl.model.CampAdminExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampAdminMapper {
    long countByExample(CampAdminExample example);

    int deleteByExample(CampAdminExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampAdmin row);

    int insertSelective(CampAdmin row);

    List<CampAdmin> selectByExample(CampAdminExample example);

    CampAdmin selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampAdmin row, @Param("example") CampAdminExample example);

    int updateByExample(@Param("row") CampAdmin row, @Param("example") CampAdminExample example);

    int updateByPrimaryKeySelective(CampAdmin row);

    int updateByPrimaryKey(CampAdmin row);
}