package com.copyctrl.mapper;

import com.copyctrl.model.CampComment;
import com.copyctrl.model.CampCommentExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampCommentMapper {
    long countByExample(CampCommentExample example);

    int deleteByExample(CampCommentExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampComment row);

    int insertSelective(CampComment row);

    List<CampComment> selectByExampleWithBLOBs(CampCommentExample example);

    List<CampComment> selectByExample(CampCommentExample example);

    CampComment selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampComment row, @Param("example") CampCommentExample example);

    int updateByExampleWithBLOBs(@Param("row") CampComment row, @Param("example") CampCommentExample example);

    int updateByExample(@Param("row") CampComment row, @Param("example") CampCommentExample example);

    int updateByPrimaryKeySelective(CampComment row);

    int updateByPrimaryKeyWithBLOBs(CampComment row);

    int updateByPrimaryKey(CampComment row);
}