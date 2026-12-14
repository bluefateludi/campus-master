package com.copyctrl.mapper;

import com.copyctrl.model.CampKind;
import com.copyctrl.model.CampKindExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampKindMapper {
    long countByExample(CampKindExample example);

    int deleteByExample(CampKindExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampKind row);

    int insertSelective(CampKind row);

    List<CampKind> selectByExample(CampKindExample example);

    CampKind selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampKind row, @Param("example") CampKindExample example);

    int updateByExample(@Param("row") CampKind row, @Param("example") CampKindExample example);

    int updateByPrimaryKeySelective(CampKind row);

    int updateByPrimaryKey(CampKind row);
}