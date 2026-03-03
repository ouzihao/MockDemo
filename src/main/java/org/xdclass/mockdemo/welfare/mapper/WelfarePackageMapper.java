package org.xdclass.mockdemo.welfare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.xdclass.mockdemo.welfare.entity.WelfarePackage;

@Mapper
public interface WelfarePackageMapper extends BaseMapper<WelfarePackage> {

    @Update("UPDATE welfare_package SET total_stock = total_stock - 1 WHERE id = #{id} AND total_stock > 0")
    int decrementStock(@Param("id") Long id);
}
