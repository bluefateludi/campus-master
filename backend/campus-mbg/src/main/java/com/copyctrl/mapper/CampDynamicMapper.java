package com.copyctrl.mapper;

import com.copyctrl.model.CampDynamic;
import com.copyctrl.model.CampDynamicExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampDynamicMapper {
    long countByExample(CampDynamicExample example);

    int deleteByExample(CampDynamicExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampDynamic row);

    int insertSelective(CampDynamic row);

    List<CampDynamic> selectByExampleWithBLOBs(CampDynamicExample example);

    List<CampDynamic> selectByExample(CampDynamicExample example);

    CampDynamic selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampDynamic row, @Param("example") CampDynamicExample example);

    int updateByExampleWithBLOBs(@Param("row") CampDynamic row, @Param("example") CampDynamicExample example);

    int updateByExample(@Param("row") CampDynamic row, @Param("example") CampDynamicExample example);

    int updateByPrimaryKeySelective(CampDynamic row);

    int updateByPrimaryKeyWithBLOBs(CampDynamic row);

    int updateByPrimaryKey(CampDynamic row);
}