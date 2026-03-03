-- load_test.lua
local counter = 0
local tags = {"electronics", "sports", "books", "fashion", "beauty", "travel"}

request = function()
    -- 随机生成 1 到 100w 之间的用户 ID
    local user_id = math.random(1, 1000000)
    -- 随机选择一个标签
    local tag = tags[math.random(1, #tags)]

    -- 拼接 URL: /analyze/{userId}/{tag}
    local path = "/analyze/user_" .. user_id .. "/" .. tag

    -- 记录请求（可选，高并发下建议关闭打印）
    -- print(path)

    return wrk.format("GET", path)
end