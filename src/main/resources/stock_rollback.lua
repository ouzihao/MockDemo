-- KEYS[1]: 礼包库存的 Redis Key
-- KEYS[2]: 用户防重参与记录的 Key
-- 返回值: 1(成功), 0(失败，可能记录不存在)

-- 1. 删除用户参与记录
local deleted = redis.call('del', KEYS[2]);

-- 2. 如果删除成功，说明用户确实参与过，需要恢复库存
if (deleted == 1) then
    redis.call('incr', KEYS[1]);
    return 1;
end;

return 0;