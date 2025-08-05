package com.hmdp;

import com.hmdp.entity.Shop;
import com.hmdp.service.IShopService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.hmdp.utils.RedisConstants.SHOP_GEO_KEY;

@SpringBootTest
class HmDianPingApplicationTests {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private IShopService shopService;

    /*@Test
    void loadShopData() {
        try {
            // 1. 查询店铺信息
            List<Shop> list = shopService.list();

            // 2. 把店铺分组，按照typeId分组，typeId一致的放到一个集合
            Map<Long, List<Shop>> map = list.stream()
                    .collect(Collectors.groupingBy(Shop::getTypeId));

            // 3. 分批完成写入Redis
            for (Map.Entry<Long, List<Shop>> entry : map.entrySet()) {
                // 3.1. 获取类型id
                Long typeId = entry.getKey();
                String key = SHOP_GEO_KEY + typeId;

                // 3.2. 获取同类型的店铺的集合
                List<Shop> value = entry.getValue();
                List<RedisGeoCommands.GeoLocation<String>> locations = new ArrayList<>(value.size());

                // 3.3. 写入redis GEOADD key 经度 纬度 member
                for (Shop shop : value) {
                    locations.add(new RedisGeoCommands.GeoLocation<>(
                            shop.getId().toString(),
                            new Point(shop.getX(), shop.getY())
                    ));
                }

                // 执行批量添加
                stringRedisTemplate.opsForGeo().add(key, locations);
                System.out.println("成功添加 " + locations.size() + " 个店铺到类型 " + typeId);
            }

            System.out.println("所有店铺位置数据已成功加载到Redis");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("加载店铺数据失败: " + e.getMessage());
        }
    }*/
    @Test
    void loadShopData() {
        // 1.查询店铺信息
        List<Shop> list = shopService.list();
        // 2.把店铺分组，按照typeId分组，typeId一致的放到一个集合
        Map<Long, List<Shop>> map = list.stream().collect(Collectors.groupingBy(Shop::getTypeId));
        // 3.分批完成写入Redis
        for (Map.Entry<Long, List<Shop>> entry : map.entrySet()) {
            // 3.1.获取类型id
            Long typeId = entry.getKey();
            String key = SHOP_GEO_KEY + typeId;
            // 3.2.获取同类型的店铺的集合
            List<Shop> value = entry.getValue();
            List<RedisGeoCommands.GeoLocation<String>> locations = new ArrayList<>(value.size());
            // 3.3.写入redis GEOADD key 经度 纬度 member
            for (Shop shop : value) {
                // stringRedisTemplate.opsForGeo().add(key, new Point(shop.getX(), shop.getY()), shop.getId().toString());
                locations.add(new RedisGeoCommands.GeoLocation<>(
                        shop.getId().toString(),
                        new Point(shop.getX(), shop.getY())
                ));
            }
            stringRedisTemplate.opsForGeo().add(key, locations);
        }
    }
}