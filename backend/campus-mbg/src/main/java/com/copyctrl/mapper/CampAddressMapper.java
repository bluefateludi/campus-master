package com.copyctrl.mapper;

import com.copyctrl.model.CampAddress;
import com.copyctrl.model.CampAddressExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampAddressMapper {
    long countByExample(CampAddressExample example);

    int deleteByExample(CampAddressExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampAddress row);

    int insertSelective(CampAddress row);

    List<CampAddress> selectByExample(CampAddressExample example);

    CampAddress selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampAddress row, @Param("example") CampAddressExample example);

    int updateByExample(@Param("row") CampAddress row, @Param("example") CampAddressExample example);

    int updateByPrimaryKeySelective(CampAddress row);

    int updateByPrimaryKey(CampAddress row);
}