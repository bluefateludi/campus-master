package com.copyctrl.mapper;

import com.copyctrl.model.CampUser;
import com.copyctrl.model.CampUserExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampUserMapper {
    long countByExample(CampUserExample example);

    int deleteByExample(CampUserExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampUser row);

    int insertSelective(CampUser row);

    List<CampUser> selectByExample(CampUserExample example);

    CampUser selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampUser row, @Param("example") CampUserExample example);

    int updateByExample(@Param("row") CampUser row, @Param("example") CampUserExample example);

    int updateByPrimaryKeySelective(CampUser row);

    int updateByPrimaryKey(CampUser row);
}