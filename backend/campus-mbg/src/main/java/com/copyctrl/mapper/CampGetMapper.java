package com.copyctrl.mapper;

import com.copyctrl.model.CampGet;
import com.copyctrl.model.CampGetExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampGetMapper {
    long countByExample(CampGetExample example);

    int deleteByExample(CampGetExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampGet row);

    int insertSelective(CampGet row);

    List<CampGet> selectByExample(CampGetExample example);

    CampGet selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampGet row, @Param("example") CampGetExample example);

    int updateByExample(@Param("row") CampGet row, @Param("example") CampGetExample example);

    int updateByPrimaryKeySelective(CampGet row);

    int updateByPrimaryKey(CampGet row);
}