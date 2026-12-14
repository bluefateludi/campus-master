package com.copyctrl.mapper;

import com.copyctrl.model.CampGoods;
import com.copyctrl.model.CampGoodsExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampGoodsMapper {
    long countByExample(CampGoodsExample example);

    int deleteByExample(CampGoodsExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampGoods row);

    int insertSelective(CampGoods row);

    List<CampGoods> selectByExample(CampGoodsExample example);

    CampGoods selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampGoods row, @Param("example") CampGoodsExample example);

    int updateByExample(@Param("row") CampGoods row, @Param("example") CampGoodsExample example);

    int updateByPrimaryKeySelective(CampGoods row);

    int updateByPrimaryKey(CampGoods row);
}