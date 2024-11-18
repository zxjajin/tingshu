package com.atguigu.tingshu.album.service;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.model.album.BaseAttribute;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategory3;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface BaseCategoryService extends IService<BaseCategory1> {


    /**
     * 查询所有分类（1、2、3级分类）
     *
     * @return
     */
    List<JSONObject> getBaseCategoryList();

    /**
     * 根据一级分类Id获取分类属性以及属性值（标签名，标签值）列表
     *
     * @param category1Id
     * @return
     */
    List<BaseAttribute> getAttributeByCategory1Id(Long category1Id);

    /**
     * 根据三级分类Id 获取到分类信息
     *
     * @param category3Id
     * @return
     */
    BaseCategoryView getCategoryView(Long category3Id);

    /**
     * 根据一级分类ID查询该一级分类下包含所有三级分类列表
     *
     * @param category1Id
     * @return
     */
    List<BaseCategory3> getTop7BaseCategory3(Long category1Id);

    /**
     * 根据一级分类ID查询当前分类包含所有二级分类以及二级分类下三级分类列表
     *
     * @param category1Id
     * @return
     */
    JSONObject getCategoryListByCategory1Id(Long category1Id);
}

