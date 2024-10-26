package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.mapper.*;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.model.album.BaseAttribute;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings({"all"})
public class BaseCategoryServiceImpl extends ServiceImpl<BaseCategory1Mapper, BaseCategory1> implements BaseCategoryService {

	@Autowired
	private BaseCategory1Mapper baseCategory1Mapper;

	@Autowired
	private BaseCategory2Mapper baseCategory2Mapper;

	@Autowired
	private BaseCategory3Mapper baseCategory3Mapper;

	private  final BaseCategoryViewMapper baseCategoryViewMapper;

	private final BaseAttributeMapper baseAttributeMapper;
	private final BaseAttributeValueMapper baseAttributeValueMapper;


	/**
	 * 查询所有分类（1、2、3级分类）
	 * @return
	 */
	public List<JSONObject> getBaseCategoryList() {
		//1.查询分类视图获取所有视图表中记录，共计401条分类数据
		ArrayList<JSONObject> list = new ArrayList<>();
		List<BaseCategoryView> baseCategoryViews = baseCategoryViewMapper.selectList(null);
		if(CollectionUtil.isNotEmpty(baseCategoryViews)){
			//2.处理一级分类，封装所有一级分类JsonObject，将一级分类对象加入到List结果
			Map<Long, List<BaseCategoryView>> category1MapList = baseCategoryViews.stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory1Id));
			//2.1采用JDK8中Stream流中分组API对集合中元素按照一级分类ID分组，得到Map集合
			//2.2遍历Map集合中元素，每遍历Map处理当前一级分类数据
			for (Map.Entry<Long, List<BaseCategoryView>> entry : category1MapList.entrySet()){
				Long category1Id = entry.getKey();
				String category1Name = entry.getValue().get(0).getCategory1Name();
				JSONObject category1JsonObject = new JSONObject();
				category1JsonObject.put("categoryId",category1Id);
				category1JsonObject.put("categoryName",category1Name);

				//3.在一级分类集合内部，封装当前分类下二级分类列表，封装二级分类JsonObject，将二级分类集合加入到一级分类“categoryChild”属性中
				Map<Long, List<BaseCategoryView>> category2MapList = entry.getValue().stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory2Id));
				ArrayList<JSONObject> categery2List = new ArrayList<>();
				for (Map.Entry<Long, List<BaseCategoryView>> entry2 : category2MapList.entrySet()){
					Long category2Id = entry2.getKey();
					String category2Name = entry2.getValue().get(0).getCategory2Name();
					JSONObject category2JsonObject = new JSONObject();
					category2JsonObject.put("categoryId",category2Id);
					category2JsonObject.put("categoryName",category2Name);

					//3.2遍历Map集合中元素，每遍历Map处理当前二级分类数据
					ArrayList<JSONObject> categery3List = new ArrayList<>();
					for (BaseCategoryView entry3 : entry2.getValue()){
						Long category3Id = entry3.getCategory3Id();
						String category3Name = entry3.getCategory3Name();
						JSONObject category3JsonObject = new JSONObject();
						category3JsonObject.put("categoryId",category3Id);
						category3JsonObject.put("categoryName",category3Name);
						categery3List.add(category3JsonObject);
					}
					category2JsonObject.put("categoryChild",categery3List);
					categery2List.add(category2JsonObject);
				}
				category1JsonObject.put("categoryChild",categery2List);
				//4.二级分类集合中，处理三级分类，封装三级分类JsonObject，将三级分类集合加入到二级分类"categoryChild"属性中
				list.add(category1JsonObject);
			}


		}


		return list;
	}

	/**
	 * 根据一级分类Id获取分类属性以及属性值（标签名，标签值）列表
	 * @param category1Id
	 * @return
	 */
	public List<BaseAttribute> getAttributeByCategory1Id(Long category1Id) {
		//方式一：采用QueryWrapper根据一级分类id查询属性列表，循环遍历根据属性ID获取属性值列表
//		List<BaseAttribute> attributes = baseAttributeMapper.selectList(new LambdaQueryWrapper<BaseAttribute>().eq(BaseAttribute::getCategory1Id, category1Id));
//		for (BaseAttribute attribute : attributes){
//			List<BaseAttributeValue> baseAttributeValues = baseAttributeValueMapper.selectList(new LambdaQueryWrapper<BaseAttributeValue>().eq(BaseAttributeValue::getAttributeId, attribute.getId()));
//			attribute.setAttributeValueList(baseAttributeValues);
//		}
//		return attributes;
		//方式二：采用动态SQL在持久层完成封装一对多的关联查询
		return baseAttributeMapper.getAttributeByCategory1Id(category1Id);
	}

	/**
	 * 根据三级分类Id 获取到分类信息
	 * @param category3Id
	 * @return
	 */
    @Override
    public BaseCategoryView getCategoryView(Long category3Id) {
		BaseCategoryView baseCategoryView = baseCategoryViewMapper.selectById(category3Id);
        return baseCategoryView;
    }
}
