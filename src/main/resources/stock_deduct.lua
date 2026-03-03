-- KEYS[1]: 礼包库存的 Redis Key (如: welfare:stock:1001) 
-- KEYS[2]: 用户防重参与记录的 Key (如: welfare:record:1001:user123) 
-- 返回值: 1(成功), 0(库存不足), -1(用户已参与过) 

-- 1. 检查用户是否已参与 
if (redis.call('exists', KEYS[2]) == 1) then 
    return -1; 
end; 

-- 2. 检查库存 
local stock = tonumber(redis.call('get', KEYS[1])); 
if (stock and stock > 0) then 
    -- 3. 扣减库存 
    redis.call('decr', KEYS[1]); 
    -- 4. 记录用户已参与 (设置过期时间防止冷数据堆积) 
    redis.call('set', KEYS[2], '1', 'EX', 86400); 
    return 1; 
end; 

return 0;