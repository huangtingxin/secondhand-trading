# ========================================
# 二手交易小程序 - 快速登录测试脚本
# ========================================

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  二手交易小程序 - 快速登录测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 步骤1: 查看数据库中的用户
Write-Host "[步骤1] 查看数据库中的用户" -ForegroundColor Yellow
Write-Host ""
Write-Host "请在MySQL中执行以下SQL查看用户列表:" -ForegroundColor Gray
Write-Host ""
Write-Host "USE secondhand_trading;" -ForegroundColor White
Write-Host "SELECT id, phone, nickname, status FROM user LIMIT 10;" -ForegroundColor White
Write-Host ""

$continue = Read-Host "查看完成后，按回车继续"

Write-Host ""
Write-Host "[步骤2] 使用测试接口登录" -ForegroundColor Yellow
Write-Host ""

$userId = Read-Host "请输入用户ID (例如: 1)"

if ([string]::IsNullOrWhiteSpace($userId)) {
    Write-Host "错误: 用户ID不能为空" -ForegroundColor Red
    pause
    exit
}

Write-Host ""
Write-Host "正在请求登录..." -ForegroundColor Green
Write-Host "URL: $baseUrl/api/auth/test-login" -ForegroundColor Gray
Write-Host "UserID: $userId" -ForegroundColor Gray
Write-Host ""

# 构建请求
$body = @{
    userId = $userId
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/test-login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $body
    
    if ($response.code -eq 200) {
        Write-Host "========================================" -ForegroundColor Green
        Write-Host "  ✓ 登录成功!" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Green
        Write-Host ""
        
        $data = $response.data
        
        Write-Host "用户信息:" -ForegroundColor Cyan
        Write-Host "  用户ID:   $($data.userId)" -ForegroundColor White
        Write-Host "  手机号:   $($data.phone)" -ForegroundColor White
        Write-Host "  昵称:     $($data.nickname)" -ForegroundColor White
        Write-Host "  头像:     $($data.avatar)" -ForegroundColor White
        Write-Host ""
        
        Write-Host "Token:" -ForegroundColor Cyan
        Write-Host "  $($data.token)" -ForegroundColor Yellow
        Write-Host ""
        
        # 保存token到文件
        $tokenFile = ".\test-token.txt"
        $data.token | Out-File -FilePath $tokenFile -Encoding utf8
        Write-Host "✓ Token已保存到: $tokenFile" -ForegroundColor Green
        Write-Host ""
        
        # 询问是否测试其他接口
        $testMore = Read-Host "是否测试其他接口? (y/n)"
        
        if ($testMore -eq "y" -or $testMore -eq "Y") {
            Write-Host ""
            Write-Host "[步骤3] 测试其他接口" -ForegroundColor Yellow
            Write-Host ""
            
            $token = $data.token
            $headers = @{
                "Authorization" = "Bearer $token"
            }
            
            Write-Host "1. 获取用户信息" -ForegroundColor Cyan
            Write-Host "2. 查看商品列表" -ForegroundColor Cyan
            Write-Host "3. 查看我的收藏" -ForegroundColor Cyan
            Write-Host ""
            
            $apiChoice = Read-Host "请选择要测试的接口"
            
            switch ($apiChoice) {
                "1" {
                    Write-Host ""
                    Write-Host "正在获取用户信息..." -ForegroundColor Green
                    try {
                        $userInfo = Invoke-RestMethod -Uri "$baseUrl/api/auth/userinfo" `
                            -Method Get `
                            -Headers $headers
                        
                        Write-Host "✓ 用户信息:" -ForegroundColor Green
                        $userInfo | ConvertTo-Json -Depth 10 | Write-Host
                    } catch {
                        Write-Host "✗ 请求失败: $($_.Exception.Message)" -ForegroundColor Red
                    }
                }
                "2" {
                    Write-Host ""
                    Write-Host "正在获取商品列表..." -ForegroundColor Green
                    try {
                        $products = Invoke-RestMethod -Uri "$baseUrl/api/products/list" `
                            -Method Get `
                            -Headers $headers
                        
                        Write-Host "✓ 商品列表:" -ForegroundColor Green
                        $products | ConvertTo-Json -Depth 10 | Write-Host
                    } catch {
                        Write-Host "✗ 请求失败: $($_.Exception.Message)" -ForegroundColor Red
                    }
                }
                "3" {
                    Write-Host ""
                    Write-Host "正在获取收藏列表..." -ForegroundColor Green
                    try {
                        $collections = Invoke-RestMethod -Uri "$baseUrl/api/collections/my" `
                            -Method Get `
                            -Headers $headers
                        
                        Write-Host "✓ 收藏列表:" -ForegroundColor Green
                        $collections | ConvertTo-Json -Depth 10 | Write-Host
                    } catch {
                        Write-Host "✗ 请求失败: $($_.Exception.Message)" -ForegroundColor Red
                    }
                }
                default {
                    Write-Host "无效的选项" -ForegroundColor Red
                }
            }
        }
        
    } else {
        Write-Host "✗ 登录失败!" -ForegroundColor Red
        Write-Host "错误信息: $($response.message)" -ForegroundColor Red
    }
    
} catch {
    Write-Host "✗ 请求失败!" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.ErrorDetails.Message) {
        Write-Host ""
        Write-Host "详细错误:" -ForegroundColor Yellow
        $_.ErrorDetails.Message | Write-Host
    }
    
    Write-Host ""
    Write-Host "可能的原因:" -ForegroundColor Yellow
    Write-Host "1. 后端服务未启动" -ForegroundColor Gray
    Write-Host "2. 用户ID不存在" -ForegroundColor Gray
    Write-Host "3. 数据库连接失败" -ForegroundColor Gray
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

pause
