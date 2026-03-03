-- grab_test.lua
-- 设置请求方法和 Header
wrk.method = "POST"
wrk.headers["Content-Type"] = "application/json"

-- 初始化随机数种子，确保每次压测产生的随机数不同
math.randomseed(os.time())

-- 生成随机字符串的辅助函数（用于模拟不同的地址）
local function randomString(length)
    local charset = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    local str = ""
    for i = 1, length do
        local rand = math.random(1, #charset)
        str = str .. string.sub(charset, rand, rand)
    end
    return str
end

-- wrk 在每次发起请求前都会调用这个 request() 函数
request = function()
    -- 随机生成 100000 到 999999 之间的 userId
    local userId = math.random(100000, 999999)

    -- 假设我们这次抢购的活动礼包 ID 是 1001
    local packageId = 1001

    -- 生成随机的收货地址
    local address = "模拟收货地址_" .. randomString(8)

    -- 拼接成 JSON 格式的 Body
    local payload = string.format('{"userId":%d, "packageId":%d, "address":"%s"}', userId, packageId, address)

    -- 返回构造好的 HTTP 请求
    return wrk.format("POST", "/api/welfare/grab", wrk.headers, payload)
end