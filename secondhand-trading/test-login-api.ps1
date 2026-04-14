# 测试登录接口
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  测试登录功能" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://192.168.2.66:8081"

# 测试1: 测试登录接口
Write-Host "[测试1] 测试登录接口 (userId=1)..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/test-login" -Method POST -ContentType "application/json" -Body '{"userId": 1}' -UseBasicParsing
    Write-Host "✓ 响应:" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 5
} catch {
    Write-Host "✗ 错误:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    if ($_.ErrorDetails) {
        Write-Host $_.ErrorDetails.Message -ForegroundColor Red
    }
}

Write-Host ""

# 测试2: 发送验证码
Write-Host "[测试2] 发送验证码 (phone=13800138000)..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/send-code" -Method POST -ContentType "application/json" -Body '{"phone": "13800138000"}' -UseBasicParsing
    Write-Host "✓ 响应:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "✗ 错误:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    if ($_.ErrorDetails) {
        Write-Host $_.ErrorDetails.Message -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
