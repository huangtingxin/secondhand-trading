# ========================================
# 二手交易小程序 - 登录测试脚本
# ========================================

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  二手交易小程序 - 登录测试脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 方式1: 使用微信登录（需要真实的微信code）
function Test-WechatLogin {
    Write-Host "[方式1] 微信登录测试" -ForegroundColor Yellow
    Write-Host "注意: 需要从微信小程序获取真实的code和phoneCode" -ForegroundColor Gray
    Write-Host ""
    
    $code = Read-Host "请输入微信登录code"
    $phoneCode = Read-Host "请输入手机号授权code (可选，直接回车跳过)"
    
    if ([string]::IsNullOrWhiteSpace($phoneCode)) {
        $phoneCode = $null
    }
    
    $body = @{
        code = $code
    }
    if ($phoneCode) {
        $body.phoneCode = $phoneCode
    }
    
    $jsonBody = $body | ConvertTo-Json
    
    Write-Host ""
    Write-Host "发送请求..." -ForegroundColor Green
    Write-Host "URL: $baseUrl/api/auth/login" -ForegroundColor Gray
    Write-Host "Body: $jsonBody" -ForegroundColor Gray
    Write-Host ""
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" `
            -Method Post `
            -ContentType "application/json" `
            -Body $jsonBody
        
        Write-Host "✓ 登录成功!" -ForegroundColor Green
        Write-Host ""
        Write-Host "返回数据:" -ForegroundColor Cyan
        $response | ConvertTo-Json -Depth 10 | Write-Host
        
        # 保存token到变量
        if ($response.data.token) {
            $global:testToken = $response.data.token
            Write-Host ""
            Write-Host "Token已保存至 `$testToken 变量" -ForegroundColor Yellow
            Write-Host "可以使用此token测试其他接口" -ForegroundColor Yellow
        }
        
    } catch {
        Write-Host "✗ 登录失败!" -ForegroundColor Red
        Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.ErrorDetails.Message) {
            Write-Host "详细错误: $($_.ErrorDetails.Message)" -ForegroundColor Red
        }
    }
}

# 方式2: 直接使用数据库中已有的用户ID生成token（测试用）
function Test-DirectToken {
    Write-Host "[方式2] 直接获取Token（测试模式）" -ForegroundColor Yellow
    Write-Host "说明: 直接从数据库查询用户并生成token，跳过微信验证" -ForegroundColor Gray
    Write-Host ""
    
    $userId = Read-Host "请输入用户ID (默认: 1)"
    if ([string]::IsNullOrWhiteSpace($userId)) {
        $userId = 1
    }
    
    Write-Host ""
    Write-Host "正在查询用户 ID: $userId ..." -ForegroundColor Green
    
    # 这里需要通过后端提供一个测试接口，或者直接在数据库中查看
    Write-Host "提示: 请在数据库中确认用户ID存在" -ForegroundColor Yellow
    Write-Host ""
    
    # 尝试调用一个测试接口（如果有的话）
    Write-Host "建议: 使用方式1进行真实登录测试" -ForegroundColor Cyan
}

# 方式3: 测试已有token是否有效
function Test-TokenValid {
    Write-Host "[方式3] 测试Token有效性" -ForegroundColor Yellow
    Write-Host ""
    
    $token = Read-Host "请输入Token (直接回车使用上次登录的token)"
    
    if ([string]::IsNullOrWhiteSpace($token)) {
        if ($global:testToken) {
            $token = $global:testToken
            Write-Host "使用上次登录的token" -ForegroundColor Gray
        } else {
            Write-Host "错误: 没有可用的token" -ForegroundColor Red
            return
        }
    }
    
    Write-Host ""
    Write-Host "正在验证token..." -ForegroundColor Green
    
    try {
        $headers = @{
            "Authorization" = "Bearer $token"
        }
        
        $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/userinfo" `
            -Method Get `
            -Headers $headers
        
        Write-Host "✓ Token有效!" -ForegroundColor Green
        Write-Host ""
        Write-Host "用户信息:" -ForegroundColor Cyan
        $response | ConvertTo-Json -Depth 10 | Write-Host
        
    } catch {
        Write-Host "✗ Token无效或已过期!" -ForegroundColor Red
        Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.ErrorDetails.Message) {
            $_.ErrorDetails.Message | Write-Host
        }
    }
}

# 主菜单
function Show-Menu {
    Write-Host ""
    Write-Host "请选择测试方式:" -ForegroundColor Cyan
    Write-Host "1. 微信登录测试（需要真实code）" -ForegroundColor White
    Write-Host "2. 直接获取Token（测试模式）" -ForegroundColor White
    Write-Host "3. 测试Token有效性" -ForegroundColor White
    Write-Host "0. 退出" -ForegroundColor White
    Write-Host ""
}

# 主循环
while ($true) {
    Show-Menu
    $choice = Read-Host "请输入选项"
    
    switch ($choice) {
        "1" { Test-WechatLogin }
        "2" { Test-DirectToken }
        "3" { Test-TokenValid }
        "0" { 
            Write-Host "退出测试脚本" -ForegroundColor Green
            break 
        }
        default { 
            Write-Host "无效的选项，请重新选择" -ForegroundColor Red 
        }
    }
    
    Write-Host ""
    Write-Host "按任意键继续..." -ForegroundColor Gray
    $null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
}
