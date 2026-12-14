package com.copyctrl.mapper;

import com.copyctrl.model.CampFound;
import com.copyctrl.model.CampFoundExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampFoundMapper {
    long countByExample(CampFoundExample example);

    int deleteByExample(CampFoundExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampFound row);

    int insertSelective(CampFound row);

    List<CampFound> selectByExample(CampFoundExample example);

    CampFound selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampFound row, @Param("example") CampFoundExample example);

    int updateByExample(@Param("row") CampFound row, @Param("example") CampFoundExample example);

    int updateByPrimaryKeySelective(CampFound row);

    int updateByPrimaryKey(CampFound row);
}