local key = KEYS[1]
local maxFailures = tonumber(ARGV[1])
local failureWindow = tonumber(ARGV[2])   -- ms
local lockDuration = tonumber(ARGV[3])    -- ms

-- Thời gian lấy từ Redis server để thống nhất nguồn thời gian giữa các instance
local t = redis.call('TIME')
local now = tonumber(t[1]) * 1000 + math.floor(tonumber(t[2]) / 1000)

local attempts = tonumber(redis.call('HGET', key, 'failedAttempts') or '0')
local windowStartedAt = tonumber(redis.call('HGET', key, 'windowStartedAt') or '0')
local lockedUntil = tonumber(redis.call('HGET', key, 'lockedUntil') or '0')

-- 1. Đang bị khóa: trả về ngay, không đếm thêm
if lockedUntil > now then
    return {1, attempts, lockedUntil}
end

-- 2. Khóa đã hết hạn: xóa trạng thái cũ
if lockedUntil > 0 then
    redis.call('DEL', key)
    attempts = 0
    windowStartedAt = 0
end

-- 3. Mở cửa sổ mới nếu chưa có hoặc đã hết hạn, ngược lại tăng bộ đếm
if windowStartedAt == 0 or now - windowStartedAt >= failureWindow then
    attempts = 1
    windowStartedAt = now
else
    attempts = attempts + 1
end

-- 4. Đạt ngưỡng: khóa và đặt TTL bằng thời gian khóa
if attempts >= maxFailures then
    lockedUntil = now + lockDuration
    redis.call('HSET', key,
        'failedAttempts', attempts,
        'windowStartedAt', windowStartedAt,
        'lockedUntil', lockedUntil)
    redis.call('PEXPIRE', key, lockDuration)
    return {1, attempts, lockedUntil}
end

-- 5. Chưa đạt ngưỡng: lưu trạng thái, TTL = phần còn lại của cửa sổ (luôn > 0)
redis.call('HSET', key,
    'failedAttempts', attempts,
    'windowStartedAt', windowStartedAt)
local ttl = windowStartedAt + failureWindow - now
redis.call('PEXPIRE', key, ttl)

return {0, attempts, 0}