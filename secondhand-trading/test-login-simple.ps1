# ========================================
# 快速登录测试 - 简化版
# ========================================

$baseUrl = "http://localhost:8080"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  快速登录测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查数据库中是否有用户
Write-Host "步骤1: 检查数据库中的用户..." -ForegroundColor Yellow
Write-Host "请登录MySQL执行以下SQL查看用户:" -ForegroundColor Gray
Write-Host "SELECT id, openid, phone, nickname FROM user LIMIT 5;" -ForegroundColor White
Write-Host ""

$hasUser = Read-Host "数据库中是否有用户? (y/n)"

if ($hasUser -eq "y" -or $hasUser -eq "Y") {
    $userId = Read-Host "请输入要测试的用户ID"
    
    Write-Host ""
    Write-Host "步骤2: 由于当前登录需要微信code，我们提供以下方案:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "方案A: 临时添加一个测试接口（推荐）" -ForegroundColor Cyan
    Write-Host "方案B: 直接在数据库中插入测试用户并手动生成token" -ForegroundColor Cyan
    Write-Host ""
    
    $choice = Read-Host "选择方案 (a/b)"
    
    if ($choice -eq "a" -or $choice -eq "A") {
        Write-Host ""
        Write-Host "正在添加测试登录接口..." -ForegroundColor Green
        
        # 这里会修改后端代码添加测试接口
        Write-Host "需要修改 AuthController.java 添加测试接口" -ForegroundColor Yellow
        Write-Host "请运行完整版的 test-login.ps1 脚本查看详细步骤" -ForegroundColor Yellow
        
    } elseif ($choice -eq "b" -or $choice -eq "B") {
        Write-Host ""
        Write-Host "请在数据库中执行以下SQL创建测试用户:" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "INSERT INTO user (openid, phone, nickname, status) VALUES (" -ForegroundColor White
        Write-Host "  'test_openid_001'," -ForegroundColor White
        Write-Host "  '13800138000'," -ForegroundColor White
        Write-Host "  '测试用户'," -ForegroundColor White
        Write-Host "  1" -ForegroundColor White
        Write-Host ");" -ForegroundColor White
        Write-Host ""
        
        $done = Read-Host "执行完成后按回车继续"
        
        Write-Host ""
        Write-Host "然后使用完整版测试脚本获取token" -ForegroundColor Yellow
    }
    
} else {
    Write-Host ""
    Write-Host "请先初始化数据库!" -ForegroundColor Red
    Write-Host "执行 resources/schema.sql 文件创建表和初始数据" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "提示: 建议使用 Postman 或 Apifox 等工具进行测试更方便" -ForegroundColor Cyan
Write-Host ""
