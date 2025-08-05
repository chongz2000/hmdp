package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.hmdp.utils.RedisConstants.CACHE_SHOPTYPE_KEY;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    private final StringRedisTemplate stringRedisTemplate;

    public ShopTypeServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public Result queryType() {
        String key = CACHE_SHOPTYPE_KEY;
        //1.从redis中查询缓存
        String shopTypeJSON = stringRedisTemplate.opsForValue().get(key);
        //2.如果缓存不为空，直接返回
        if(StrUtil.isNotBlank(shopTypeJSON)){
            List<ShopType> shopTypes = JSONUtil.toList(shopTypeJSON, ShopType.class);
            return Result.ok(shopTypes);
        }
        //3.为空，查询
       List<ShopType> shopTypes = query().orderByAsc("sort").list();

        //4.判断数据库中是否存在
        if(shopTypes == null){
            //4.1不存在
            return Result.fail("分类不存在！");
        }
        //4.2存在
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(shopTypes));
        return Result.ok(shopTypes);
    }
}
