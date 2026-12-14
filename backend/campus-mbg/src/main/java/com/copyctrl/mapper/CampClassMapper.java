package com.copyctrl.mapper;

import com.copyctrl.model.CampClass;
import com.copyctrl.model.CampClassExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampClassMapper {
    long countByExample(CampClassExample example);

    int deleteByExample(CampClassExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampClass row);

    int insertSelective(CampClass row);

    List<CampClass> selectByExample(CampClassExample example);

    CampClass selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampClass row, @Param("example") CampClassExample example);

    int updateByExample(@Param("row") CampClass row, @Param("example") CampClassExample example);

    int updateByPrimaryKeySelective(CampClass row);

    int updateByPrimaryKey(CampClass row);
}