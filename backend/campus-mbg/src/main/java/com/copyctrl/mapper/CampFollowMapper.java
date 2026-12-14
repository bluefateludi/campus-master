package com.copyctrl.mapper;

import com.copyctrl.model.CampFollow;
import com.copyctrl.model.CampFollowExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampFollowMapper {
    long countByExample(CampFollowExample example);

    int deleteByExample(CampFollowExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampFollow row);

    int insertSelective(CampFollow row);

    List<CampFollow> selectByExample(CampFollowExample example);

    CampFollow selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampFollow row, @Param("example") CampFollowExample example);

    int updateByExample(@Param("row") CampFollow row, @Param("example") CampFollowExample example);

    int updateByPrimaryKeySelective(CampFollow row);

    int updateByPrimaryKey(CampFollow row);
}