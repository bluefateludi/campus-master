package com.copyctrl.mapper;

import com.copyctrl.model.CampOrder;
import com.copyctrl.model.CampOrderExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampOrderMapper {
    long countByExample(CampOrderExample example);

    int deleteByExample(CampOrderExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampOrder row);

    int insertSelective(CampOrder row);

    List<CampOrder> selectByExample(CampOrderExample example);

    CampOrder selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampOrder row, @Param("example") CampOrderExample example);

    int updateByExample(@Param("row") CampOrder row, @Param("example") CampOrderExample example);

    int updateByPrimaryKeySelective(CampOrder row);

    int updateByPrimaryKey(CampOrder row);
}